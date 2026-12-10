package com.rutacolca.infraestructura.pago;

import com.rutacolca.dominio.pago.EstadoCobro;
import com.rutacolca.dominio.pago.MetodoPago;
import com.rutacolca.dominio.pago.ResultadoPago;
import com.rutacolca.dominio.pago.TipoPago;
import com.rutacolca.dominio.reserva.Reserva;

public class PagoYape implements MetodoPago {
    private final ClientePasarela cliente;

    public PagoYape(ClientePasarela cliente) { this.cliente = cliente; }

    @Override public TipoPago tipo() { return TipoPago.YAPE; }

    @Override public ResultadoPago cobrar(Reserva reserva, String claveIdempotencia) {
        try {
            String id = cliente.post("/billetera/cobros", reserva.getMontoTotal().toPlainString(), claveIdempotencia);
            return new ResultadoPago(EstadoCobro.APROBADO, id);
        } catch (RuntimeException e) {
            return ResultadoPago.noDisponible();
        }
    }

    @Override public EstadoCobro consultarEstado(String claveIdempotencia) {
        try {
            return EstadoCobro.valueOf(cliente.get("/billetera/cobros/" + claveIdempotencia));
        } catch (RuntimeException e) {
            return EstadoCobro.NO_DISPONIBLE;
        }
    }
}
