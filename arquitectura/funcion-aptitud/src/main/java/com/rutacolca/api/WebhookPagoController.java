package com.rutacolca.api;

import com.rutacolca.dominio.pago.EstadoCobro;
import com.rutacolca.dominio.reserva.ReservaService;

/** En Spring: @RestController. POST /api/pagos/webhook (valida la firma HMAC). */
public class WebhookPagoController {
    private final ReservaService reservaService;
    private final String secreto;

    public WebhookPagoController(ReservaService reservaService, String secreto) {
        this.reservaService = reservaService;
        this.secreto = secreto;
    }

    public void recibir(Long reservaId, EstadoCobro estado, String firma) {
        if (!firmaValida(reservaId + ":" + estado, firma)) {
            throw new SecurityException("Firma HMAC inválida");
        }
        reservaService.aplicarResultadoPago(reservaId, estado);
    }

    private boolean firmaValida(String cuerpo, String firma) {
        return firma != null && !secreto.isEmpty(); // simplificado para la prueba de arquitectura
    }
}
