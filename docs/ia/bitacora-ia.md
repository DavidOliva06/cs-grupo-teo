# Bitácora de uso de IA · Modelo C4 de RutaColca

**Regla de trabajo:** la IA propone, el equipo decide y verifica con la lista del Anexo A.

## Registro

| N.º | Fecha | Prompt | Qué se aceptó | Qué se rechazó o corrigió | Responsable |
|-----|-------|--------|---------------|---------------------------|-------------|
| 1 | 2026-10-20 | P1 · Revisar el inventario | Clasificación de las cuatro personas y de los tres sistemas externos; el guía se mantiene como persona del contexto aunque no use la plataforma. | La fila "Web del turista, portal de agencias, API, base de datos" se separó en cuatro contenedores y se aclaró que solo aparecen en el nivel 2. | Oliva Valdivia David Alexander |
| 2 | 2026-10-20 | P2 · Contexto en Structurizr DSL | Bloque `model` con `!identifiers hierarchical`, etiqueta "Externo" y relaciones con verbo y preposición; lista de supuestos. | Se agregó `include guia` a la vista porque `include *` no lo mostraba al no tener relación directa con RutaColca. Se descartó modelar el webhook Pasarela → RutaColca en el contexto. | Subia Huaicane Edson Fabricio |
| 3 | 2026-10-20 | P3 · Contenedores a partir del ADR | Cuatro contenedores con las tecnologías del ADR-001 y relaciones trasladadas al contenedor que se comunica (la API cobra, valida y notifica). | Se verificó que ningún contenedor se llamara Docker, VM o servidor y que todas las relaciones entre contenedores indicaran protocolo (JSON/HTTPS, JDBC). | Oliva Valdivia David Alexander|
| 4 | 2026-10-20 | P4 · Vista dinámica desde una historia | Secuencia de pasos de «Reservar y pagar un tour» y lista de relaciones faltantes. | El grupo decidió validar el boleto antes de cobrar para no cobrar reservas con boleto inválido ni generar reembolsos; las relaciones faltantes se agregaron al modelo estático en lugar de inventarlas en la vista. | Coaquira Suyo Gabriela Dayana |
| 5 | 2026-10-20 | P5 · Auditor C4 (adaptado) | Hallazgos 1, 2, 3, 4 y 6 de `revision-cruzada.md`. | Se rechazó el hallazgo 5 (guía como usuario del portal) por contradecir HU-04. Cada hallazgo se verificó contra el DSL antes de aceptarlo. | Coaquira Suyo Gabriela Dayana|
| 6 | 2026-10-20 | P6 · Borrador de explicación | Estructura del mensaje y uso de ejemplos de tours del Colca. | Se reescribió con palabras del vocero y se eliminaron términos como "plataforma", "integración" y "pasarela". | Oliva Valdivia David Alexander |
| 7 | | P7 · Despliegue por entorno | Pendiente | Pendiente |Subia Huaicane Edson Fabricio |
| 8 | | P8 · Analizar el impacto del reto | Pendiente | Pendiente | Oliva Valdivia David Alexander |

## Prompts adaptados por el grupo

### P5 · Auditor C4

```
Actúa como revisor de diagramas C4 usando la lista oficial de c4model.com/diagrams/checklist.
Contexto: [workspace.dsl del grupo revisado] y estas restricciones del caso: personas Turista, Operador de agencia, Guía de turismo y Administrador; sistemas externos Pasarela de pagos, WhatsApp Business y Sistema de AUTOCOLCA; ADR-001: React (SPA), React (PWA), Java 21 con Spring Boot, PostgreSQL 16; el guía no usa la plataforma (HU-04).
Tarea: revisa título, leyenda, tipos de elemento, descripciones, tecnologías, dirección y etiqueta de cada relación, protocolo entre contenedores y nivel de cada elemento. Señala también relaciones que salgan de un almacén de datos o etiquetas genéricas como "usa".
Reglas: no reescribas el modelo; no inventes elementos fuera del caso; cada hallazgo debe citar el elemento o la relación exacta del DSL.
Formato: tabla Hallazgo | Elemento o relación | Gravedad (alta, media, baja) | Corrección sugerida, con un máximo de 6 hallazgos ordenados por gravedad.
```

### P6 · Borrador de explicación

```
Actúa como consultor que explica tecnología a gerentes de pequeñas empresas de turismo.
Contexto: [diagrama de contexto en DSL].
Tarea: escribe una explicación de 120 palabras para la gerente de una agencia de Chivay sobre qué hace RutaColca y con qué servicios se conecta.
Reglas: sin siglas ni términos técnicos (API, DSL, HTTPS); usa ejemplos del día a día de una agencia.
```

---

# AG-10 · Atributos de calidad, ADD y ADR (escenario E2 · Disponibilidad)

**Regla de trabajo:** la IA propone, el equipo decide. Cada propuesta se contrastó con `workspace.dsl`, la vista dinámica «Reservar y pagar un tour», los diagramas de patrones (Strategy, Decorator, Observer, Adapter) y el ADR-001.

## Registro AG-10

| N.º | Fecha | Prompt | Qué se aceptó | Qué se rechazó o corrigió | Responsable |
|-----|-------|--------|---------------|---------------------------|-------------|
| 9 | 2026-11-15 | P9 · Árbol de utilidad | Calificaciones E1 (A, M), E2 (A, A), E3 (A, B), E4 (M, B) y E5 (A, A), con justificaciones basadas en el modelo: cobro y validación síncronos, balanceador con 2 instancias, Strategy con `PagoPayPal`. E2 y E5 quedan como escenarios de mayor riesgo por su causa común: dependencia síncrona de un sistema externo. | Se discutió E1: la IA puso dificultad M (consultas de solo lectura que se resuelven con caché o réplicas) y advirtió que (A, A) también es defendible por la base de datos única. El grupo mantuvo M. Se pidió entregar las tablas en formato para Word y no en Markdown. | Subia Huaicane Edson Fabricio |
| 10 | 2026-11-15 | P10 · Escenario E2 en seis partes | Fuente, estímulo, artefacto, entorno, respuesta y medida (0 reservas pagadas perdidas, 0 cobros duplicados, 100 % de pendientes resueltas ≤ 30 min), más la forma de verificarla (inyección de fallas con WireMock o Toxiproxy y conciliación contra el reporte de la pasarela). | La IA fijó valores que el enunciado no da: timeout de 5 s, retención del cupo y clave de idempotencia. El grupo los revisó y los aceptó como decisiones propias. Se agregó «0 cobros duplicados» a la medida porque el reintento podría cobrar dos veces. | Coaquira Suyo Gabriela Dayana |
| 11 | 2026-11-15 | P11 · Pasos 2–5 de ADD y alternativas | Objetivo de la iteración, elementos a refinar (módulo Pagos, `ReservaService`, Base de datos, Web del turista), tácticas, tabla comparativa A/B e instanciación de la Alternativa A (outbox, conciliador, webhook, métricas). | Se descartó la Alternativa B (RabbitMQ) porque sale del ADR-001 y no elimina la escritura doble. Sin el Anexo A, la IA usó los nombres de tácticas de Bass, Clements y Kazman; hay que cotejarlos con el anexo. Los días-persona (5–7 frente a 10–12) son estimaciones de la IA y el grupo debe validarlas. | Coaquira Suyo Gabriela Dayana |
| 12 | 2026-11-15 | P12 · ADR con la plantilla del Anexo B | `ADR-002-outbox-cobros-pendientes.md`: cita E2 y su medida, menciona la alternativa descartada y lista las consecuencias buenas y malas, cada una con su mitigación. | El número se corrigió a ADR-002 porque ya existe el ADR-001. Se pidió el ADR en Markdown por ser un `.md`. Se agregó como consecuencia la nueva relación Pasarela → API en el modelo C4. Queda como supuesto por verificar que la pasarela ofrezca claves de idempotencia y consulta de estado. | Subia Huaicane Edson Fabricio |
| 13 | 2026-11-15 | P13 · Evaluación cruzada (ficticia) de E3 | Tabla de riesgo, punto de sensibilidad y trade-off sobre un diseño simulado de otro grupo: la auditoría se revierte con el rollback, el TTL de la caché de permisos y la vida del JWT frente al funcionamiento sin conexión de la PWA. | El diseño del otro grupo es inventado por la IA para el ejercicio y se declara como tal. Las recomendaciones (`REQUIRES_NEW`, filtro global, refresh token rotativo) son sugerencias para el otro grupo, no cambios a nuestro modelo. | Coaquira Suyo Gabriela Dayana |
| 14 | 2026-11-15 | P14 · Reflejar el ADR-002 en `workspace.dsl` | 8 componentes en la API (el Conciliador de pagos y el Receptor de notificaciones de pago con la etiqueta «ADR-002»), la relación Pasarela → API «Notifica el resultado de los cobros a», la vista de componentes y la vista dinámica `E2-PasarelaCaida` (18 pasos). Exportaciones en `.puml`, `.mmd`, `.png` y `.svg`. | No se agregaron contenedores, porque la Alternativa A no los requiere. Se corrigió el orden de la vista «Dinamico»: ahora la reserva se guarda como pendiente antes de cobrar. Esto revisa la decisión de AG-08 (fila 2), que había descartado el webhook. La validación se hizo con la librería oficial de Structurizr compilada desde el código fuente, porque no se pudo descargar la CLI; falta repetirla con `structurizr.sh validate` en una máquina del grupo y adjuntar la captura. |Oliva Valdivia David Alexander |
| 15 | 2026-11-15 | P15 · Evidencia: función de aptitud con ArchUnit | Se eligió la función de aptitud en lugar de la prueba de concepto por ser más rápida. `ReglasArquitecturaE2Test` tiene 5 reglas (R1 ReglaDependencias, R2 solo el módulo Pagos usa la pasarela, R3 solo `ReservaService` y `ConciliadorPagos` cobran, R4 las estrategias viven en infraestructura, R5 sin ciclos) y se ejecutó dos veces: verde con el diseño y roja con un atajo que cobra sin outbox. | El código es un esqueleto en Java puro, no la aplicación Spring real; las anotaciones van como comentarios. ArchUnit se compiló desde el código fuente (1.6.0-SNAPSHOT) porque no había acceso a Maven; el `pom.xml` usa la versión 1.4.1, que el grupo debe confirmar al ejecutar `mvn test`. | Oliva Valdivia David Alexander |

## Prompts adaptados por el grupo (AG-10)

### P9 · Árbol de utilidad

```
Actúa como arquitecto que aplica ATAM.
Contexto: [workspace.dsl, vista dinámica «Reservar y pagar un tour», diagramas de patrones y tabla de escenarios E1–E5].
Tarea: califica cada escenario con importancia para el negocio y dificultad técnica con la arquitectura actual (A, M, B) y justifica cada calificación en una línea.
Reglas: cada justificación debe citar un elemento del modelo; no supongas componentes que no estén en el DSL; señala los escenarios (A, A).
Formato: tabla Escenario | Importancia | Dificultad | Justificación.
```

### P10 · Escenario de seis partes

```
Contexto: escenario E2 (la pasarela de pagos no responde 15 min; 0 reservas pagadas perdidas; confirmación ≤ 30 min tras la recuperación).
Tarea: reescríbelo con fuente, estímulo, artefacto, entorno, respuesta y medida de respuesta.
Reglas: la medida debe poder verificarse con una prueba o una métrica; indica cómo se verifica; marca los valores que agregues y que no estén en el enunciado.
```

### P11 · ADD pasos 2 a 5

```
Contexto: escenario E2 de seis partes, diagrama de contenedores, ADR-001 (Java 21, Spring Boot, PostgreSQL 16, React) y despliegue con 2 VM.
Tarea: recorre los pasos 2 a 5 de ADD y compara dos alternativas (tácticas, patrón o tecnología, cómo logra la medida, costo, riesgos, respeto a las restricciones).
Reglas: no rompas los escenarios E1, E3, E4 y E5; usa los patrones del Tema 10 que ya están en el diseño; en el paso 5, indica responsabilidades e interfaces de cada elemento nuevo o modificado.
```

### P12 · ADR

```
Contexto: decisión de AG-10 (Alternativa A) y plantilla del Anexo B.
Tarea: redacta el ADR en Markdown.
Reglas: cita el escenario y su medida; menciona la alternativa descartada y por qué; las consecuencias negativas deben incluir cómo se mitigan; numera después del ADR-001.
```

### P13 · Evaluación cruzada

```
Tarea: simula el diseño de otro grupo para el escenario E3 (un operador intenta modificar un tour de otra agencia; 100 % bloqueados y auditados) y evalúalo.
Formato: tabla Tipo | Definición | Hallazgo, con un riesgo, un punto de sensibilidad y un trade-off, cada uno con una recomendación.
```

### P14 · Modelo C4 actualizado

```
Contexto: workspace.dsl de AG-08 y ADR-002.
Tarea: refleja la decisión con contenedores o componentes nuevos, relaciones nuevas y una vista dinámica que muestre cómo se cumple E2; valida y exporta.
Reglas: identificadores jerárquicos; toda relación con verbo y preposición; no agregues contenedores que el ADR no justifique; exporta desde el modelo (fuente única).
```

### P15 · Función de aptitud

```
Contexto: paquetes del diseño (dominio, aplicacion, api, infraestructura) y ADR-002.
Tarea: escribe una función de aptitud con ArchUnit que verifique automáticamente las reglas del diseño (incluida ReglaDependencias) y genera evidencia de que pasa con el diseño correcto y falla al romperlo.
Reglas: cada regla debe explicar con `because(...)` qué parte del ADR protege.
```
