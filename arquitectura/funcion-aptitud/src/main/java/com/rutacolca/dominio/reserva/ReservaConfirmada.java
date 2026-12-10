package com.rutacolca.dominio.reserva;

/** Evento del patrón Observer, publicado AFTER_COMMIT. */
public record ReservaConfirmada(Long reservaId, Long salidaId) {}
