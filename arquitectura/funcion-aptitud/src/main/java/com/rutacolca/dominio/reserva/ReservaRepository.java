package com.rutacolca.dominio.reserva;

/** Puerto de persistencia de reservas y cupos. */
public interface ReservaRepository {
    Reserva guardarPendiente(SolicitudReserva solicitud);
    Reserva buscar(Long reservaId);
    void actualizar(Reserva reserva);
}
