package com.rutacolca.dominio.reserva;

import java.util.List;

/** Puerto del outbox de cobros pendientes. */
public interface CobroPendienteRepository {
    void registrar(CobroPendiente cobro);
    List<CobroPendiente> tomarPendientes(int limite); // SELECT ... FOR UPDATE SKIP LOCKED
    void cerrar(Long reservaId);
}
