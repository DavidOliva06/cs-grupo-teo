package com.rutacolca.dominio.pago;

import com.rutacolca.dominio.reserva.Reserva;

/** Strategy de cobro (ADR-002: timeout, circuit breaker y clave de idempotencia). */
public interface MetodoPago {
    TipoPago tipo();
    ResultadoPago cobrar(Reserva reserva, String claveIdempotencia);
    EstadoCobro consultarEstado(String claveIdempotencia);
}
