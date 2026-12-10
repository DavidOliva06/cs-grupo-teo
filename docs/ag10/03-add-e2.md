# AG-10 · Paso 3: ADD aplicado a E2 (Disponibilidad)

## Tabla 8. Pasos de ADD aplicados al caso

| Paso ADD | Qué hacemos en AG-10 |
|----------|----------------------|
| 2. Objetivo de la iteración | Lograr que una caída de 15 min de la pasarela no haga perder ninguna reserva pagada ni produzca cobros duplicados, y que todas las reservas pendientes se confirmen o se liberen en ≤ 30 min tras la recuperación. Sin romper los demás escenarios: la espera de la pasarela no bloquea las búsquedas (E1), el canal nuevo de la pasarela está autenticado (E3), agregar PayPal sigue costando ≤ 3 días-persona (E4) y el boleto se sigue validando antes del cobro (E5). |
| 3. Elementos a refinar | API de RutaColca: módulo Pagos (`MetodoPago` y sus implementaciones) y `ReservaService`. Base de datos: tabla de cobros pendientes y estado de reserva nuevo. Web del turista: pantalla de «pago en verificación». Relación nueva: Pasarela de pagos → API «Notifica el resultado del cobro a» (JSON/HTTPS). |
| 4. Conceptos de diseño | Tácticas de disponibilidad. Detectar fallas: timeout y monitor (circuit breaker). Recuperarse: reintento con espera creciente, degradación (aceptar la reserva como pendiente) y resincronización de estado (conciliación con la pasarela). Prevenir fallas: transacción (reserva y cobro pendiente juntos) e idempotencia. Patrones: Circuit Breaker, Transactional Outbox y Retry, más Strategy (`MetodoPago`) y Observer (`ReservaConfirmada`), que ya estaban en el diseño. |
| 5. Instanciar | Ver la tabla de instanciación (Alternativa A). |

## Comparación de alternativas

| Criterio | Alternativa A: Outbox en PostgreSQL y conciliador programado | Alternativa B: Cola de mensajes (RabbitMQ) con un worker de pagos |
|----------|-------------------------------------------------------------|-------------------------------------------------------------------|
| Tácticas | Timeout, circuit breaker, degradación, transacción, reintento, idempotencia y resincronización de estado. | Timeout, degradación, reintento mediante redelivery, cola de errores (dead-letter) e idempotencia. |
| Patrón o tecnología | Transactional Outbox, Circuit Breaker y Retry con Resilience4j; `@Scheduled` con ShedLock; webhook de la pasarela. Todo dentro de la API actual (Java 21, Spring Boot, PostgreSQL 16). | Productor–Consumidor con RabbitMQ como contenedor nuevo y un worker de pagos en Spring Boot. |
| Cómo logra la medida | La reserva `PAGO_PENDIENTE` y su cobro pendiente se guardan en la misma transacción (0 pérdidas). Cuando la pasarela vuelve, el conciliador (cada 1 min) consulta o reintenta cada cobro con la misma clave de idempotencia (0 duplicados) y confirma o libera la reserva; el backlog de 15 min se resuelve en minutos (≤ 30 min). | Cada cobro se publica en la cola y se reintenta con espera creciente hasta que la pasarela vuelva; el worker confirma o libera. Para no perder mensajes necesita confirmaciones del broker e idempotencia; los fallos definitivos van a la dead-letter. |
| Costo (desarrollo y operación) | Unos 5–7 días-persona. Operación casi nula: usa la API y el PostgreSQL gestionado existentes. | Unos 10–12 días-persona. Un servicio más que pagar y vigilar, con monitoreo y respaldos propios. |
| Riesgos | Doble ejecución del conciliador con 2 instancias (mitigado con ShedLock o `FOR UPDATE SKIP LOCKED`); token de pago vencido antes del reintento; carga mínima por la consulta periódica. | Nuevo punto de falla; escritura doble PostgreSQL–RabbitMQ que, sin outbox, puede perder cobros; más complejidad operativa. |
| ¿Respeta las restricciones? | Sí: no agrega contenedores ni tecnologías fuera del ADR-001. | Parcialmente: agrega un contenedor y una tecnología fuera del ADR-001; requeriría un ADR nuevo. |

**Decisión:** Alternativa A (ver `arquitectura/adr/ADR-002-outbox-cobros-pendientes.md`).

## Paso 5: Instanciar (Alternativa A)

| Elemento | Nuevo o modificado | Responsabilidad | Interfaz |
|----------|--------------------|-----------------|----------|
| `ReservaService` | Modificado | En una sola transacción crea la reserva `PAGO_PENDIENTE`, retiene el cupo y registra el cobro pendiente; luego confirma o libera según el resultado y publica `ReservaConfirmada` (Observer). | `confirmarReserva(solicitud): Reserva`; `aplicarResultadoPago(reservaId, resultado): void` |
| `MetodoPago` (Strategy), `PagoTarjeta`, `PagoYape` | Modificado | Cobrar con timeout de 5 s, circuit breaker y clave de idempotencia; consultar el estado de un cobro. | `cobrar(reserva, claveIdempotencia): ResultadoPago`; `consultarEstado(claveIdempotencia): EstadoCobro` |
| Tabla `cobro_pendiente` (outbox) | Nuevo | Guarda cada cobro no terminado: reserva_id, clave_idempotencia, token_pago, intentos, estado, creado_en, proximo_intento. | JPA desde la API |
| `ConciliadorPagos` | Nuevo | Cada 1 min, si el circuit breaker no está abierto, toma los cobros pendientes (SKIP LOCKED), consulta su estado y confirma, reintenta o libera. | `procesarPendientes(): void` (`@Scheduled` + ShedLock) |
| `WebhookPagoController` | Nuevo | Recibe la notificación de la pasarela, valida la firma HMAC (E3) y aplica el mismo flujo idempotente. | `POST /api/pagos/webhook` |
| Web del turista | Modificado | Muestra «Tu pago se está verificando» y consulta el estado hasta que la reserva se confirme o se libere. | `GET /api/reservas/{id}/estado` |
| Métricas y alerta | Nuevo | Exponen la cantidad de reservas `PAGO_PENDIENTE` y la antigüedad de la más vieja; alertan si alguna supera 30 min tras la recuperación. | Micrometer / Actuator: `/actuator/metrics` |

**Efecto en los demás escenarios:**

- **E1:** el timeout y el circuit breaker liberan los hilos de la API, así que las búsquedas no se degradan.
- **E3:** el webhook solo acepta notificaciones firmadas.
- **E4:** `PagoPayPal` solo tiene que implementar también `consultarEstado`.
- **E5:** el mismo outbox y conciliador se puede reutilizar cuando AUTOCOLCA no responda.

> Nota: los nombres de las tácticas son los de Bass, Clements y Kazman; hay que cotejarlos con el Anexo A. Los días-persona son estimaciones.
