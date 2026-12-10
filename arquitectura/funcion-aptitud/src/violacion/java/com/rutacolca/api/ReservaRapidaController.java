package com.rutacolca.api;

import com.rutacolca.dominio.pago.ResultadoPago;
import com.rutacolca.dominio.reserva.Reserva;
import com.rutacolca.infraestructura.pago.ClientePasarela;
import com.rutacolca.infraestructura.pago.PagoTarjeta;

import java.math.BigDecimal;

/**
 * VIOLACIÓN INTENCIONAL: "atajo" que cobra directamente desde el controlador,
 * sin guardar antes la reserva PAGO_PENDIENTE ni el cobro_pendiente (outbox).
 * Si la pasarela cae a mitad del cobro, el pago se pierde: rompe E2.
 */
public class ReservaRapidaController {
    private final PagoTarjeta pago = new PagoTarjeta(new ClientePasarela());

    public ResultadoPago cobrarYa(Long salidaId) {
        Reserva reserva = new Reserva(null, salidaId, new BigDecimal("150.00"));
        return pago.cobrar(reserva, "sin-clave");
    }
}
