package com.rutacolca.dominio.pago;

/** Estado de un cobro según la pasarela. NO_DISPONIBLE = la pasarela no respondió. */
public enum EstadoCobro { APROBADO, RECHAZADO, INEXISTENTE, NO_DISPONIBLE }
