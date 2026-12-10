package com.rutacolca.infraestructura.persistencia;

import com.rutacolca.dominio.reserva.CobroPendiente;
import com.rutacolca.dominio.reserva.CobroPendienteRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** En Spring: JDBC con SELECT ... FOR UPDATE SKIP LOCKED sobre cobro_pendiente. Aquí, en memoria. */
public class CobroPendienteRepositoryJdbc implements CobroPendienteRepository {
    private final Map<Long, CobroPendiente> tabla = new LinkedHashMap<>();

    @Override public void registrar(CobroPendiente c) { tabla.put(c.reservaId(), c); }
    @Override public List<CobroPendiente> tomarPendientes(int limite) {
        return new ArrayList<>(tabla.values()).subList(0, Math.min(limite, tabla.size()));
    }
    @Override public void cerrar(Long reservaId) { tabla.remove(reservaId); }
}
