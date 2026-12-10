package com.rutacolca.dominio.reserva;

/** Puerto para publicar eventos de dominio (en Spring: ApplicationEventPublisher). */
public interface PublicadorEventos {
    void publicar(Object evento);
}
