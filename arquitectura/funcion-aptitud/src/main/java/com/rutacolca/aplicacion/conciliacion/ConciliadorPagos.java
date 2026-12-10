package com.rutacolca.aplicacion.conciliacion;

import com.rutacolca.dominio.pago.EstadoCobro;
import com.rutacolca.dominio.pago.MetodoPago;
import com.rutacolca.dominio.pago.SelectorMetodoPago;
import com.rutacolca.dominio.reserva.CobroPendiente;
import com.rutacolca.dominio.reserva.CobroPendienteRepository;
import com.rutacolca.dominio.reserva.ReservaRepository;
import com.rutacolca.dominio.reserva.ReservaService;

/** En Spring: @Component con @Scheduled(fixedDelay = 60000) y @SchedulerLock (ShedLock). */
public class ConciliadorPagos {
    private final CobroPendienteRepository cobrosPendientes;
    private final ReservaRepository reservas;
    private final SelectorMetodoPago selectorPago;
    private final ReservaService reservaService;

    public ConciliadorPagos(CobroPendienteRepository cobrosPendientes, ReservaRepository reservas,
                            SelectorMetodoPago selectorPago, ReservaService reservaService) {
        this.cobrosPendientes = cobrosPendientes;
        this.reservas = reservas;
        this.selectorPago = selectorPago;
        this.reservaService = reservaService;
    }

    public void procesarPendientes() {
        for (CobroPendiente cobro : cobrosPendientes.tomarPendientes(100)) {
            MetodoPago metodo = selectorPago.obtener(cobro.tipoPago());
            EstadoCobro estado = metodo.consultarEstado(cobro.claveIdempotencia());
            if (estado == EstadoCobro.INEXISTENTE) {   // nunca llegó a la pasarela: se reintenta con la misma clave
                estado = metodo.cobrar(reservas.buscar(cobro.reservaId()), cobro.claveIdempotencia()).estado();
            }
            reservaService.aplicarResultadoPago(cobro.reservaId(), estado);
        }
    }
}
