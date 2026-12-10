# AG-10 · Paso 2: Escenario E2 (Disponibilidad)

ID: **E2** · Atributo: **Disponibilidad**

| Parte | Contenido del grupo |
|-------|---------------------|
| Fuente | Pasarela de pagos (sistema externo). |
| Estímulo | La pasarela deja de responder durante 15 min: los cobros terminan en timeout o en error 5xx, incluso los de turistas que ya ingresaron sus datos de pago. |
| Artefacto | API de RutaColca (`ReservaService` y el módulo Pagos con la estrategia `MetodoPago`) y la Base de datos (reservas y cupos). |
| Entorno | Pico de temporada alta (julio–agosto), con turistas confirmando reservas al mismo tiempo; el boleto ya fue validado con AUTOCOLCA. |
| Respuesta | La API corta la espera a los 5 s, deja la reserva en estado `PAGO_PENDIENTE` reteniendo el cupo y avisa al turista que su pago se está verificando. Cuando la pasarela vuelve, consulta o reintenta cada cobro pendiente con su clave de idempotencia. Si el cobro fue aprobado, confirma la reserva; si no, libera el cupo y avisa al turista. |
| Medida de respuesta | 0 reservas pagadas perdidas; 0 cobros duplicados; el 100 % de las reservas `PAGO_PENDIENTE` se confirman o se liberan en ≤ 30 min tras la recuperación. |

## Cómo se verifica

- **Prueba de inyección de fallas:** se simula la pasarela con WireMock o Toxiproxy, se la deja sin responder 15 min mientras corren N reservas concurrentes y luego se restablece.
- **Conciliación:** el reporte de cobros de la pasarela debe coincidir al 100 % con la tabla de reservas, sin duplicados.
- **Tiempo:** entre la recuperación y la última reserva pendiente resuelta deben pasar ≤ 30 min.
- **En producción:** dos métricas, la cantidad de reservas `PAGO_PENDIENTE` y la antigüedad de la más vieja.

Valores fijados por el grupo que el enunciado no da: timeout de 5 s, retención del cupo mientras la reserva está pendiente y clave de idempotencia igual al id de la reserva.
