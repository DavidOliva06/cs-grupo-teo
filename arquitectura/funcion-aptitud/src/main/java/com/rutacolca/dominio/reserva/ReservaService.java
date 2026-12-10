package com.rutacolca.dominio.reserva;

import com.rutacolca.dominio.boleto.ValidadorBoleto;
import com.rutacolca.dominio.pago.EstadoCobro;
import com.rutacolca.dominio.pago.MetodoPago;
import com.rutacolca.dominio.pago.ResultadoPago;
import com.rutacolca.dominio.pago.SelectorMetodoPago;

/** En Spring: @Service. Orquesta la reserva y el cobro según el ADR-002. */
public class ReservaService {
    private final ValidadorBoleto validadorBoleto;
    private final SelectorMetodoPago selectorPago;
    private final ReservaRepository reservas;
    private final CobroPendienteRepository cobrosPendientes;
    private final PublicadorEventos publicador;

    public ReservaService(ValidadorBoleto validadorBoleto, SelectorMetodoPago selectorPago,
                          ReservaRepository reservas, CobroPendienteRepository cobrosPendientes,
                          PublicadorEventos publicador) {
        this.validadorBoleto = validadorBoleto;
        this.selectorPago = selectorPago;
        this.reservas = reservas;
        this.cobrosPendientes = cobrosPendientes;
        this.publicador = publicador;
    }

    /** 1) valida el boleto, 2) guarda reserva + outbox (una transacción), 3) intenta cobrar. */
    public Reserva confirmarReserva(SolicitudReserva solicitud) {
        if (!validadorBoleto.validar(solicitud.numeroBoleto()).valido()) {
            throw new IllegalArgumentException("Boleto turístico inválido");
        }
        Reserva reserva = reservas.guardarPendiente(solicitud);              // @Transactional
        String clave = String.valueOf(reserva.getId());
        cobrosPendientes.registrar(new CobroPendiente(reserva.getId(), clave,
                solicitud.tipoPago(), solicitud.tokenPago(), 0));            // misma transacción

        MetodoPago metodo = selectorPago.obtener(solicitud.tipoPago());
        ResultadoPago resultado = metodo.cobrar(reserva, clave);
        aplicarResultadoPago(reserva.getId(), resultado.estado());
        return reservas.buscar(reserva.getId());
    }

    /** Lo usan este servicio, el ConciliadorPagos y el WebhookPagoController. */
    public void aplicarResultadoPago(Long reservaId, EstadoCobro estado) {
        Reserva reserva = reservas.buscar(reservaId);
        switch (estado) {
            case APROBADO -> {
                reserva.confirmar();
                reservas.actualizar(reserva);
                cobrosPendientes.cerrar(reservaId);
                publicador.publicar(new ReservaConfirmada(reservaId, reserva.getSalidaId()));
            }
            case RECHAZADO -> {
                reserva.liberar();
                reservas.actualizar(reserva);
                cobrosPendientes.cerrar(reservaId);
            }
            default -> { /* NO_DISPONIBLE o INEXISTENTE: queda PAGO_PENDIENTE para el conciliador */ }
        }
    }
}
