# AG-10 · Evaluación cruzada (ficticia) del escenario E3 (Seguridad)

**Grupo revisado:** Grupo N.º __ (ficticio) · **Grupo revisor:** Grupo N.º __ · **Escenario:** E3

**Escenario evaluado:** un operador intenta modificar un tour de otra agencia. Medida: el 100 % de los intentos se bloquean y se auditan.

## Diseño propuesto por el otro grupo (ADR-003: Autorizar las escrituras por agencia en la API)

| Elemento | Decisión del otro grupo |
|----------|-------------------------|
| Autenticación | La API emite un JWT con los claims operadorId, agenciaId y rol. El token dura 12 h para que el Portal de agencias (PWA) funcione sin conexión. |
| Autorización | Cada endpoint de escritura lleva `@PreAuthorize("@autorizador.esDueno(#tourId)")`; `AutorizadorAgencia` compara el agenciaId del token con la agencia dueña del tour. |
| Caché de permisos | `AutorizadorAgencia` guarda en caché (Caffeine, en memoria de cada instancia) las relaciones tour → agencia y operador → agencia, con TTL de 10 min. |
| Auditoría | Un aspecto AOP (`AuditoriaAspect`, `@Around`) registra cada intento en la tabla `auditoria`, dentro de la misma transacción del caso de uso. |
| Respuesta | HTTP 403 y registro del intento. |

## Hallazgos

| Tipo | Definición | Hallazgo en el diseño del otro grupo |
|------|------------|--------------------------------------|
| Riesgo | Decisión que puede impedir cumplir un escenario. | La auditoría se escribe en la misma transacción del caso de uso. Al bloquear un intento se lanza `AccessDeniedException`, la transacción hace rollback y el registro de auditoría se borra con ella: los intentos bloqueados no quedan auditados y no se cumple el «100 % auditados». Además, la regla se aplica endpoint por endpoint: un endpoint nuevo (por ejemplo, la sincronización por lote de la PWA) que olvide la anotación ni siquiera bloquea. **Recomendación:** auditar en una transacción independiente (`Propagation.REQUIRES_NEW`) o antes de evaluar el permiso; aplicar la verificación en un filtro global de Spring Security; agregar una prueba que recorra todos los endpoints de escritura con un token de otra agencia y espere 403 y un registro de auditoría. |
| Punto de sensibilidad | Parámetro del que depende mucho una medida (p. ej., el tiempo de espera). | El TTL de 10 min de la caché de permisos. Si un operador cambia de agencia o el administrador suspende una agencia, hasta por 10 min la caché sigue autorizando con el dato viejo. Con 2 instancias y cachés separadas, una puede bloquear y la otra no. Con TTL = 0 se cumple la medida a costa de una consulta por escritura; con TTL alto aparece una ventana de accesos indebidos. **Recomendación:** invalidar la caché por evento o leer la agencia dueña en la misma consulta de la escritura (`WHERE id = ? AND agencia_id = ?`). |
| Trade-off | Decisión que mejora un atributo y empeora otro. | El token de 12 h mejora la disponibilidad del Portal de agencias (registrar reservas presenciales sin conexión toda la jornada) pero empeora la seguridad: si se pierde la tablet o se revoca a un operador, el token sigue siendo válido hasta 12 h. Acortarlo mejora la seguridad pero impide sincronizar tras una caída larga de la red. **Recomendación:** access token de 15 min con refresh token rotativo y revocable en el servidor; la PWA guarda las reservas offline sin token y las sincroniza al renovar la sesión, verificando en la API la agencia dueña de cada registro. |

**Conclusión:** el diseño bloquea bien el caso simple, pero tal como está no cumple la parte de «auditados». Hay que corregir el riesgo antes de aceptar el ADR y documentar el punto de sensibilidad y el trade-off en sus Consecuencias.
