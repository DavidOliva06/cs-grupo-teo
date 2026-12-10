package com.rutacolca.infraestructura.pago;

import java.time.Duration;

/** Cliente HTTP de la pasarela. En Spring: RestClient con Resilience4j (@TimeLimiter 5 s, @CircuitBreaker). */
public class ClientePasarela {
    public static final Duration TIMEOUT = Duration.ofSeconds(5);

    public String post(String ruta, String cuerpo, String claveIdempotencia) {
        throw new UnsupportedOperationException("Sin red en la prueba de arquitectura");
    }

    public String get(String ruta) {
        throw new UnsupportedOperationException("Sin red en la prueba de arquitectura");
    }
}
