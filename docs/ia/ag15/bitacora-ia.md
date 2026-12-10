# Bitácora de uso de IA · AG-15 (HU-RC-21, revisar un PR de la IA)

**Regla de trabajo:** la IA propone; la especificación dice qué; las pruebas y las compuertas verifican; el equipo entiende y aprueba. Datos ficticios; ninguna clave ni dato personal en prompts o código.

## Registro

| N.º | Fecha | Prompt / herramienta | Qué se aceptó | Qué se rechazó o corrigió | Tiempo | Responsable |
|-----|-------|----------------------|---------------|---------------------------|--------|-------------|
| 1 | 10/12/2026 | P1 · IA como segunda revisora (Gemini «Hydrogen», modo Alto) | Confirmó los 6 defectos del código y el de las pruebas. Se tomaron dos aportes: las pruebas revisan un solo campo del resultado y el código está fuera de `rutacolca/`. | Se rechazó como defecto la falta de anotaciones de tipo (no lo exigen ni la spec ni las compuertas). Se corrigió su afirmación de que «lluvia» siempre da 0 % (depende de las horas). Se mantuvo la gravedad del grupo (crítica, alta o media) en lugar de su «alta» general. | __ min | ________ |

## Prompts utilizados

### P1 · La IA como segunda revisora

Prompt del enunciado con el contexto pegado: ver [`evidencia/p1-prompt.txt`](evidencia/p1-prompt.txt). Respuesta: [`evidencia/p1-respuesta-gemini.md`](evidencia/p1-respuesta-gemini.md).
