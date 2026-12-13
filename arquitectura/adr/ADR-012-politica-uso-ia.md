# ADR-012: Usar asistentes de IA solo con especificación, compuertas en CI y revisión humana

Estado: Aceptado · Fecha: 12/12/2026 · Origen: AG-15 (HU-RC-21) · Numeración tomada de la Guía de laboratorio N.º 12

## Contexto

En el AG-15 un asistente de IA abrió un Pull Request con la función `calcular_reembolso` y afirmó que «todas las pruebas pasan (3/3)». La revisión del grupo encontró seis defectos en el código y uno en sus pruebas: una dependencia inexistente (`reembolsos_peru`), inyección de comandos con `shell=True`, un correo que la historia no pedía, el límite del agente escrito a mano (500 en lugar de `politica.LIMITE_AGENTE`), dinero en `float`, el borde de 72 h mal implementado y una prueba que confirmaba su propio error.

Sobre ese borrador, las pruebas de la especificación dieron 8 fallas de 15 y las compuertas 2/7, aunque la cobertura era 94 %. En cambio, la versión hecha con un agente guiado por `AGENTS.md`, la spec y las pruebas escritas antes dio 15/15 y 7/7, sin correcciones al asistente.

El equipo seguirá usando IA en las próximas historias de RutaColca (pruebas, revisión, documentación y código). Hace falta una regla común que diga cuándo y cómo, para que la calidad no dependa de quién escribe el prompt.

Restricciones relevantes:

- Las reglas de negocio viven en `rutacolca/politica.py` (AG-13) y no se duplican.
- Las 7 compuertas de `calidad/verificar.py` ya corren en cada Pull Request (`.github/workflows/calidad.yml`).
- Datos ficticios: ningún dato personal, clave ni token en prompts, código o pruebas.
- Herramientas con licencia educativa o gratuita, sin costo para el grupo.

## Alternativas consideradas

- **A · Uso libre («vibe coding»):** cada integrante usa la IA como prefiera y fusiona si «parece que funciona». Es lo que produjo el PR del AG-15.
- **B · Prohibir la IA en código de producción:** solo se permite para explicar o documentar.
- **C · Ingeniería asistida:** la IA se usa en cualquier tarea, pero solo con contexto obligatorio (`AGENTS.md` y spec), pruebas escritas desde la spec antes del código, compuertas en CI, revisión humana y bitácora.

## Decisión

Se elige la **Alternativa C**, con estas reglas:

| Decisión | Opción del equipo | Por qué | Cómo se verifica |
|----------|-------------------|---------|------------------|
| Herramientas permitidas | Asistentes con licencia educativa o gratuita (Claude Code, GitHub Copilot, Gemini) | Datos y licencias claros | Lista en este ADR |
| Contexto obligatorio | `AGENTS.md` y `specs/<historia>/spec.md` antes de pedir código | La IA adivina menos y respeta las reglas del proyecto | Revisión del Pull Request |
| Pruebas | Se escriben desde la spec, antes del código; la IA no las modifica | Evita pruebas complacientes como `test_reembolso_medio` | Diff de `tests/` en el PR |
| Verificación | 7/7 compuertas en CI y revisión humana con el Anexo A | Ninguna compuerta sola basta (94 % de cobertura con 6 defectos) | GitHub Actions y aprobación del PR |
| Comprensión | No se fusiona lo que el equipo no puede explicar | La responsabilidad es del equipo, no del asistente | Pregunta en la revisión |
| Datos | Solo ficticios; nunca claves ni datos personales | Privacidad y seguridad | Revisión del PR |
| Trazabilidad | Bitácora de IA por actividad y mención del asistente en el PR | Saber qué generó la IA y cuánto se corrigió | `docs/ia/**/bitacora-ia.md` |

Se descarta la **Alternativa A** porque el AG-15 mostró su costo: el PR pasaba sus propias pruebas y aun así tenía dos defectos críticos de seguridad.

Se descarta la **Alternativa B** porque renuncia a una ganancia demostrada: con contexto y pruebas, el agente implementó la historia en una sesión, sin correcciones y consultando las dos ambigüedades de la spec en lugar de suponer.

## Consecuencias

\+ La calidad no depende del prompt de cada persona: el contexto, las pruebas y las compuertas son los mismos para todos.  
\+ Los defectos típicos del código generado (dependencias inventadas, `shell=True`, reglas duplicadas, bordes omitidos) se detectan antes del merge.  
\+ La bitácora permite medir el efecto real de la IA en el equipo (tiempo por tarea, correcciones, compuertas al primer intento) en lugar de suponerlo.

\- Escribir la spec y las pruebas antes toma tiempo; en historias pequeñas puede parecer más lento. Se acepta porque ese tiempo se recupera en la revisión.  
\- Dos defectos escapan a todas las compuertas automáticas: el alcance no pedido y las pruebas que confirman su propio error. Solo los detecta la revisión humana, así que no se puede omitir aunque CI esté en verde.  
\- La lista de herramientas cambia rápido. Se revisa al inicio de cada semestre o cuando una herramienta cambie su licencia o su política de datos.

## Métricas para revisar esta decisión

| Métrica | Qué indica | Cómo obtenerla |
|---------|------------|----------------|
| Tiempo por tarea, con y sin IA | Productividad real, no percibida | Bitácora de IA |
| Compuertas al primer intento | Calidad del código propuesto | Historial de GitHub Actions |
| Cambios pedidos en la revisión | Retrabajo que genera la IA | Comentarios del Pull Request |
| Defectos después de fusionar | Estabilidad del cambio | Issues etiquetados |
