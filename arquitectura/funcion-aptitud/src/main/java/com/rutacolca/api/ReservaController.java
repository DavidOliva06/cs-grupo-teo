package com.rutacolca.api;

import com.rutacolca.dominio.reserva.Reserva;
import com.rutacolca.dominio.reserva.ReservaService;
import com.rutacolca.dominio.reserva.SolicitudReserva;

/** En Spring: @RestController. POST /api/reservas y GET /api/reservas/{id}/estado. */
public class ReservaController {
    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) { this.reservaService = reservaService; }

    public String crear(SolicitudReserva solicitud) {
        Reserva reserva = reservaService.confirmarReserva(solicitud);
        return reserva.getEstado().name(); // 202 "Tu pago se está verificando" si sigue PAGO_PENDIENTE
    }
}
