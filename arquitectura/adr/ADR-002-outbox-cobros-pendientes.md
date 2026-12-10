# ADR-002: Registrar los cobros pendientes en un outbox de PostgreSQL y conciliarlos con la pasarela al recuperarse

Estado: Aceptado · Fecha: 15/11/2026 · Escenario: E2

## Contexto

En el flujo «Reservar y pagar un tour», la API de RutaColca valida el boleto con AUTOCOLCA, cobra a través de la pasarela de pagos y recién después guarda la reserva. El cobro es síncrono. Si la pasarela no responde, la solicitud falla o se queda esperando. Si la pasarela aprueba un cobro pero su respuesta se pierde, el turista queda cobrado sin reserva.

El escenario **E2 (Disponibilidad)**, calificado (A, A) en el árbol de utilidad, plantea que la pasarela no responda durante 15 min en temporada alta. Exige **0 reservas pagadas perdidas**, **0 cobros duplicados** y que **el 100 % de las reservas pendientes se resuelvan en ≤ 30 min tras la recuperación**.

Restricciones relevantes:

- Tecnologías del ADR-001: Java 21 con Spring Boot, PostgreSQL 16 gestionado, React.
- Despliegue con 2 VM de la API en Docker detrás de un balanceador.
- No agregar contenedores sin un ADR nuevo.
- La espera de la pasarela no debe frenar las búsquedas (E1).
- El boleto se sigue validando antes del cobro (E5).

## Alternativas consideradas

- **A:** tácticas de timeout, circuit breaker, degradación (aceptar la reserva como pendiente), transacción, reintento idempotente y resincronización de estado. Patrones Transactional Outbox, Circuit Breaker y Retry (Resilience4j), con un conciliador programado (`@Scheduled` con ShedLock) y un webhook firmado de la pasarela, todo dentro de la API actual.
- **B:** tácticas de timeout, degradación, reintento por redelivery y cola de errores (dead-letter). Patrón Productor–Consumidor con RabbitMQ como contenedor nuevo y un worker de pagos que consume la cola de cobros.

## Decisión

Se elige la **Alternativa A**, porque cumple las tres partes de la medida:

- **0 pérdidas:** la reserva `PAGO_PENDIENTE` y su registro en la tabla `cobro_pendiente` se guardan en la misma transacción, así que ningún pago se pierde aunque fallen la pasarela o una instancia de la API.
- **0 duplicados:** cada intento de cobro usa una clave de idempotencia igual al id de la reserva.
- **≤ 30 min:** cuando el circuit breaker detecta que la pasarela volvió, el conciliador (cada 1 min) y el webhook confirman la reserva o liberan el cupo. El backlog de 15 min se resuelve en minutos.

Se descarta la **Alternativa B** por tres razones:

- Agrega un contenedor y una tecnología que no están en el ADR-001.
- No elimina el riesgo de fondo: la escritura doble entre PostgreSQL y RabbitMQ igual necesitaría un outbox para garantizar 0 pérdidas.
- Cuesta el doble de desarrollo (unos 10–12 días-persona frente a 5–7) y suma un servicio más que operar.

## Consecuencias

\+ Ninguna reserva pagada se pierde: la reserva y su cobro pendiente se guardan juntos.  
\+ No hay infraestructura nueva: usa la API y el PostgreSQL gestionado que ya existen, sin cambiar el despliegue.  
\+ El timeout y el circuit breaker liberan los hilos de la API, así que las búsquedas no se degradan cuando cae la pasarela (protege E1).  
\+ La medida se puede verificar en producción con dos métricas (cantidad de reservas `PAGO_PENDIENTE` y antigüedad de la más vieja) y en pruebas, simulando la pasarela con WireMock o Toxiproxy.  
\+ El mismo mecanismo de outbox y conciliador se puede reutilizar para E5 cuando AUTOCOLCA no responda.

\- La reserva deja de confirmarse al instante: durante la caída, el turista ve «Tu pago se está verificando». Se mitiga con una pantalla clara y un aviso automático al confirmarse (evento `ReservaConfirmada`, patrón Observer).  
\- Los cupos retenidos por reservas pendientes pueden bloquear ventas durante la caída. Se mitiga liberándolos si el token de pago vence o si la reserva pasa un plazo máximo sin respuesta.  
\- Con 2 instancias de la API, el conciliador podría procesar dos veces el mismo cobro. Se mitiga con ShedLock y `SELECT … FOR UPDATE SKIP LOCKED`, además de la clave de idempotencia.  
\- El webhook expone un endpoint público. Se mitiga validando la firma HMAC de la pasarela (E3).  
\- La decisión depende de que la pasarela ofrezca claves de idempotencia y consulta de estado del cobro. Se verifica en su documentación antes de implementar; si no las ofrece, se concilia además con su reporte diario de cobros.  
\- `MetodoPago` gana el método `consultarEstado`, así que cada estrategia nueva (por ejemplo `PagoPayPal`) debe implementarlo. Es un costo menor que mantiene E4 en ≤ 3 días-persona.  
\- La consulta periódica agrega carga a la base de datos. Es mínima, y se mitiga con un índice por estado y próximo intento.  
\- El modelo C4 gana la relación Pasarela de pagos → API de RutaColca «Notifica el resultado del cobro a» (JSON/HTTPS). Se agregó al `workspace.dsl` junto con la vista de componentes y la vista dinámica `E2-PasarelaCaida`; los diagramas se exportaron de nuevo.
