package com.rutacolca.dominio.pago;

public record ResultadoPago(EstadoCobro estado, String codigoTransaccion) {
    public static ResultadoPago noDisponible() { return new ResultadoPago(EstadoCobro.NO_DISPONIBLE, null); }
}
