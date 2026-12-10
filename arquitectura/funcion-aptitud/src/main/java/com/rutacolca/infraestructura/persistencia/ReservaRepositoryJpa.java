package com.rutacolca.infraestructura.persistencia;

import com.rutacolca.dominio.reserva.Reserva;
import com.rutacolca.dominio.reserva.ReservaRepository;
import com.rutacolca.dominio.reserva.SolicitudReserva;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/** En Spring: adaptador JPA sobre PostgreSQL. Aquí, en memoria. */
public class ReservaRepositoryJpa implements ReservaRepository {
    private final Map<Long, Reserva> tabla = new HashMap<>();
    private long secuencia = 0;

    @Override public Reserva guardarPendiente(SolicitudReserva s) {
        Reserva r = new Reserva(++secuencia, s.salidaId(), new BigDecimal("150.00"));
        tabla.put(r.getId(), r);
        return r;
    }
    @Override public Reserva buscar(Long id) { return tabla.get(id); }
    @Override public void actualizar(Reserva r) { tabla.put(r.getId(), r); }
}
