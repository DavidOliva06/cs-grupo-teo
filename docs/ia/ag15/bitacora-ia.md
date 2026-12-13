# Bitácora de uso de IA · AG-15 (HU-RC-21, revisar un PR de la IA)

**Regla de trabajo:** la IA propone; la especificación dice qué; las pruebas y las compuertas verifican; el equipo entiende y aprueba. Datos ficticios; ninguna clave ni dato personal en prompts o código.

## Registro

| N.º | Fecha | Prompt / herramienta | Qué se aceptó | Qué se rechazó o corrigió | Tiempo | Responsable |
|-----|-------|----------------------|---------------|---------------------------|--------|-------------|
| 1 | 10/12/2026 | P1 · IA como segunda revisora (Gemini «Hydrogen», modo Alto) | Confirmó los 6 defectos del código y el de las pruebas. Se tomaron dos aportes: las pruebas revisan un solo campo del resultado y el código está fuera de `rutacolca/`. | Se rechazó como defecto la falta de anotaciones de tipo (no lo exigen ni la spec ni las compuertas). Se corrigió su afirmación de que «lluvia» siempre da 0 % (depende de las horas). Se mantuvo la gravedad del grupo (crítica, alta o media) en lugar de su «alta» general. | 12 min | Oliva Valdivia David Alexander |
| 2 | 10/12/2026 | P2 · Agente en modo TDD (Claude Code, Claude Opus 5.5) con `AGENTS.md`: implementar `rutacolca/reembolso.py` tarea por tarea con las pruebas de `tests/` | T1 a T4 aprobadas una por una: porcentaje con bordes `>= 72` y `>= 24`; monto en `Decimal` con `ROUND_HALF_UP`; derivación con `politica.LIMITE_AGENTE`; validación con `ValueError` (incluye texto, `NaN` y booleanos). Resultado: 15/15 pruebas y 7/7 compuertas. | **0 correcciones.** El agente hizo 2 consultas que pide `AGENTS.md`: (1) el límite del agente se compara con el monto del reembolso y no con el pagado (el grupo lo confirmó); (2) el tope de S/ 10 000 queda como `MONTO_MAXIMO` en `reembolso.py` y no en `politica.py` (el grupo lo aceptó). | 15 min | Subia Huaicane Edson Fabricio/Coaquira Suyo Gabriela Dayana |
| 3 | 12/12/2026 | P3 · Redacción del ADR-012 de política de uso de IA (Claude, Claude Opus 5.5) a partir de la diapositiva 24 del Tema 15 y la evidencia del AG-15 | Estructura del ADR (contexto, tres alternativas, decisión, consecuencias y métricas) y la tabla de decisiones. | Se verificaron contra el repositorio las cifras citadas (8/15, 2/7, 94 %, 15/15, 7/7 y 0 correcciones). La numeración 012 se mantuvo por la Guía N.º 12 aunque el único ADR previo es el 002. | 20 min | Subia Huaicane Edson Fabricio |

## Prompts utilizados

### P1 · La IA como segunda revisora

Prompt del enunciado con el contexto pegado: ver [`evidencia/p1-prompt.txt`](evidencia/p1-prompt.txt). Respuesta: [`evidencia/p1-respuesta-gemini.md`](evidencia/p1-respuesta-gemini.md).

### P2 · Implementación con TDD en modo agente

```
Lee AGENTS.md, specs/hu-rc-21/spec.md, rutacolca/politica.py y tests/test_reembolso.py.
Implementa rutacolca/reembolso.py con TDD, una tarea a la vez:
T1 porcentaje por motivo y anticipación; T2 monto en Decimal con redondeo mitad hacia arriba;
T3 derivación según politica.LIMITE_AGENTE; T4 validación de entradas; T5 compuertas.
En cada tarea: muestra la prueba en rojo, escribe el código mínimo, muéstrala en verde,
enseña el diff y espera nuestra aprobación antes de seguir. No modifiques tests/ ni spec.md.
```

Evidencia de cada tarea en `evidencia/tdd/t1.txt` … `t5.txt`.

### P3 · Redacción del ADR-012

```
Con la diapositiva 24 del Tema 15 (política de uso de IA) y la evidencia del AG-15
(revision-pr.md, bitácora y salidas de verificar.py), redacta el ADR-012 de RutaColca
con el formato del ADR-002: contexto, alternativas, decisión, consecuencias y métricas.
Usa solo cifras que estén en el repositorio.
```
