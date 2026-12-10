package com.rutacolca.dominio.reserva;

import com.rutacolca.dominio.pago.TipoPago;

/** Registro del outbox: se guarda en la misma transacción que la reserva PAGO_PENDIENTE. */
public record CobroPendiente(Long reservaId, String claveIdempotencia, TipoPago tipoPago, String tokenPago, int intentos) {}
