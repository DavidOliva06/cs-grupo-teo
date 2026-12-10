# AG-10 · Paso 1: Árbol de utilidad

Calificación de cada escenario por importancia para el negocio y dificultad técnica con la arquitectura actual (A = alta, M = media, B = baja). Fuente: `arquitectura/workspace.dsl`, vista dinámica «Reservar y pagar un tour» y diagramas de `arquitectura/patrones/`.

| Escenario | Importancia (A/M/B) | Dificultad (A/M/B) | Justificación (una línea) |
|-----------|:-------------------:|:------------------:|---------------------------|
| E1 Rendimiento | A | M | En julio, agosto y feriados largos, si la búsqueda es lenta se pierde la venta; ya hay balanceador y 2 instancias de la API, pero no hay caché y todo cae sobre una sola instancia de PostgreSQL. |
| E2 Disponibilidad | A | A | Perder una reserva pagada es perder dinero y confianza; el cobro es síncrono dentro de la solicitud de reserva, sin cola, reintentos ni webhook de la pasarela. |
| E3 Seguridad | A | B | Que una agencia altere los tours de otra rompe la confianza del consorcio; toda escritura pasa por una sola API, así que basta filtrar por agencia en Spring Security y auditar en PostgreSQL. |
| E4 Modificabilidad | M | B | Ayuda con turistas extranjeros, pero tarjeta y billetera ya cubren la mayoría de pagos; el patrón Strategy (`MetodoPago`) ya contempla `PagoPayPal` sin tocar `ReservaService`. |
| E5 Interoperabilidad | A | A | Cobrar con un boleto inválido incumple una exigencia legal y genera reembolsos; la validación es síncrona y no hay estado pendiente ni proceso que revalide en ≤ 2 h. |

**Escenarios (A, A), los de mayor riesgo:** E2 Disponibilidad y E5 Interoperabilidad. Los dos tienen la misma causa: la API depende de forma síncrona de un sistema externo dentro del flujo «Reservar y pagar un tour» y no tiene ningún mecanismo asíncrono para completar la reserva después.

> Nota: E1 podría calificarse (A, A) por la base de datos única; se dejó en M porque son consultas de solo lectura que se resuelven con caché y réplicas.
