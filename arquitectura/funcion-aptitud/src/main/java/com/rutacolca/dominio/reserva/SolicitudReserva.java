package com.rutacolca.dominio.reserva;

import com.rutacolca.dominio.pago.TipoPago;

public record SolicitudReserva(Long salidaId, String numeroBoleto, TipoPago tipoPago, String tokenPago) {}
