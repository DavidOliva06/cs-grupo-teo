package com.rutacolca.dominio.reserva;

import java.math.BigDecimal;

public class Reserva {
    private final Long id;
    private final Long salidaId;
    private final BigDecimal montoTotal;
    private EstadoReserva estado = EstadoReserva.PAGO_PENDIENTE;

    public Reserva(Long id, Long salidaId, BigDecimal montoTotal) {
        this.id = id;
        this.salidaId = salidaId;
        this.montoTotal = montoTotal;
    }

    public Long getId() { return id; }
    public Long getSalidaId() { return salidaId; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public EstadoReserva getEstado() { return estado; }
    public void confirmar() { estado = EstadoReserva.CONFIRMADA; }
    public void liberar() { estado = EstadoReserva.LIBERADA; }
}
