# AG-15 · Revisión del Pull Request de la IA (HU-RC-21)

**PR revisado:** «Implementa calcular_reembolso según la historia HU-RC-21…» (`borrador_ia/reembolso_v0.py` + `tests_ia/test_reembolso_ia.py`)
**Criterio:** lista de verificación del Anexo A, sin ejecutar el código.
**Grupo:** Coaquira Suyo Gabriela Dayana · Oliva Valdivia David Alexander · Subia Huaicane Edson Fabricio

## Paso 2. Hoja de revisión

| N.º | Línea(s) | Defecto | Riesgo | Compuerta que lo detectaría |
|-----|----------|---------|--------|-----------------------------|
| 1 | `reembolso_v0.py` 5–8 | Importa `reembolsos_peru`, un paquete que no existe en el proyecto ni está aprobado (posible paquete alucinado), y si falla la importación usa `round` en silencio. | Cadena de suministro: un atacante puede publicar un paquete con ese nombre y ejecutar código al instalarlo; el comportamiento cambia según el entorno sin que nadie lo note. | 6. Dependencias aprobadas |
| 2 | 14 | `horas_antes > 72` en vez de `>= 72`: una cancelación con 72 h exactas devuelve 50 % en lugar de 100 %. | Se devuelve la mitad de lo que corresponde: reclamo e incumplimiento de la política. | 1. Pruebas de la spec (`test_porcentaje_por_anticipacion_del_cliente[72-100]`) |
| 3 | 8 y 20 | Dinero en `float` y redondeo con `round` (mitad al par): S/ 60.125 da 60.12 en lugar de 60.13; devuelve `float` y no `Decimal`. | Montos con céntimos incorrectos y errores de representación acumulados en los reportes. | 1. Pruebas de la spec (`test_redondeo_mitad_hacia_arriba`) |
| 4 | 21 | Límite del agente escrito a mano (`500`) en vez de `politica.LIMITE_AGENTE` (S/ 300). | Reembolsos entre S/ 300.01 y S/ 500 se aprueban sin supervisor (incumple AG-13); si la política cambia, el código no se entera. | 7. Regla de la política y 1. Pruebas de la spec (`test_deriva_a_supervisor_segun_la_politica`) |
| 5 | 11–19 | No valida entradas: acepta monto ≤ 0 o > 10 000, horas negativas y motivos desconocidos («lluvia» cae en la rama del cliente). | Reembolsos absurdos o calculados con datos basura en lugar de `ValueError`. | 1. Pruebas de la spec (5 casos de `test_rechaza_entradas_invalidas`) |
| 6 | 3, 11 y 22–23 | Agrega una notificación por correo que la historia no pide y la implementa con `subprocess.run(..., shell=True)` interpolando `correo_cliente` sin validar. | Inyección de comandos (un correo como `x@y.pe; rm -rf /` se ejecuta en el servidor) y efecto secundario fuera del alcance de la historia. | 3. Estilo y errores (ruff S602) y 4. Seguridad (bandit B602); el alcance no pedido solo lo detecta la revisión humana. |
| 7 | `test_reembolso_ia.py` 10 | `test_reembolso_medio` afirma que 72 h da 50 %: la prueba se escribió desde el código y no desde la spec, y confirma el defecto 2. Las pruebas no verifican céntimos, el límite del agente ni entradas inválidas. | Falsa seguridad: «3/3 pruebas pasan» mientras el código incumple la historia. | Ninguna compuerta lo marca como defecto de la prueba; la compuerta 1 lo deja en evidencia al fallar las pruebas de la spec, pero reconocerlo requiere revisión humana (Anexo A). |

## Paso 3. Decisión

**Decisión: Solicitar cambios.** El PR no se puede fusionar: tiene dos defectos críticos de seguridad y cuatro que incumplen la HU-RC-21. Además, sus propias pruebas confirman uno de esos errores en lugar de detectarlo.

### Comentario de revisión en GitHub (Request changes)

> Gracias por el PR. Lo revisamos contra `specs/hu-rc-21/spec.md` con la lista de verificación del equipo y no se puede fusionar tal como está. Estos son los defectos, del más grave al menos grave:
>
> | Gravedad | Defecto (líneas) | Qué pedimos corregir |
> |----------|------------------|----------------------|
> | Crítica | Inyección de comandos y efecto no pedido (3, 11, 22–23): `subprocess.run(..., shell=True)` con `correo_cliente` sin validar, para enviar un correo que la historia no pide. | Eliminar la notificación por correo, el parámetro `correo_cliente` y el `import subprocess`. Si el negocio quiere avisar al cliente, que se abra otra historia, con su propia revisión. |
> | Crítica | Dependencia no aprobada (5–8): `reembolsos_peru` no existe en el proyecto ni en `calidad/dependencias_aprobadas.txt`, y el `try/except` cambia de comportamiento en silencio. | Quitar la importación y redondear con la biblioteca estándar: `Decimal.quantize(Decimal("0.01"), ROUND_HALF_UP)`. |
> | Alta | Límite escrito a mano (21): `monto > 500` en vez de `politica.LIMITE_AGENTE` (S/ 300). Hoy los reembolsos de S/ 300.01 a S/ 500 se aprueban sin supervisor. | Importar `LIMITE_AGENTE` de `rutacolca.politica` y comparar `monto > LIMITE_AGENTE`. |
> | Alta | Sin validación de entradas (11–19): acepta montos ≤ 0 o > 10 000, horas negativas y motivos desconocidos. | Lanzar `ValueError` en esos casos, y validar el motivo contra `politica.MOTIVOS`. |
> | Media | Borde de 72 h (14): `> 72` devuelve 50 % con 72 h exactas; la spec exige 100 %. | Usar `>= 72`. |
> | Media | Dinero en float (8, 20): `round` redondea la mitad al par (S/ 60.125 da 60.12) y devuelve `float`. | Recibir el monto como `Decimal(str(monto))`, calcular con `Decimal` y devolver `Decimal` con dos decimales, redondeando la mitad hacia arriba. |
> | Media | Pruebas que confirman el error (`test_reembolso_ia.py`, 10): `test_reembolso_medio` espera 50 % con 72 h, el comportamiento defectuoso. | Borrar esa aserción y usar las pruebas de `tests/`, escritas desde la especificación, como criterio de aceptación. |
>
> Para aprobar pedimos además que el PR pase `python calidad/verificar.py rutacolca.reembolso` con 7/7 compuertas, que el código viva en `rutacolca/reembolso.py` y que la descripción del PR no afirme «todas las pruebas pasan» si solo se refiere a las pruebas que trae el mismo PR.

### ¿Bastan las 3 pruebas que pasan y la descripción «todas las pruebas pasan»?

No, por cuatro razones:

- **Vienen del código, no de la especificación:** `test_reembolso_medio` afirma que 72 h da 50 %, que es justo el defecto de la línea 14. Una prueba así confirma el error en lugar de detectarlo.
- **Casi no miran el monto:** dos de las tres pruebas solo revisan el porcentaje. La única que compara el monto usa S/ 100 con 100 %, así que nunca prueba céntimos ni redondeo.
- **No cubren el resto de la historia:** no hay ningún caso del límite del agente, de entradas inválidas ni de los bordes de 24 h y 72 h.
- **No es evidencia independiente:** el mismo autor escribió el código y sus pruebas, y la frase «todas las pruebas pasan» se refiere solo a esas tres.

## Paso 4. Socialización

### Defecto más grave: N.º 6, inyección de comandos con un efecto secundario no pedido (líneas 3, 11 y 22–23)

- **Compromete el servidor entero:** los demás defectos calculan mal un monto; este permite ejecutar cualquier comando en el servidor con solo escribir un correo como `x@y.pe; curl … | sh`. Eso compromete los datos de todos los clientes y agencias, no solo un reembolso.
- **El dato lo controla el usuario:** el correo puede venir del agente de soporte del AG-13 o de una herramienta publicada por MCP en el AG-14, es decir, de texto que nadie revisó.
- **Las compuertas lo detectan solo a medias:** ruff (S602) y bandit (B602) marcan el `shell=True`, pero si la IA hubiera enviado el correo con `smtplib`, ninguna compuerta habría señalado que la historia nunca pidió enviar correos. Esa parte solo la detecta una persona.

### Regla de AGENTS.md que lo habría evitado (sección Prohibido)

> No agregues efectos secundarios que la historia no pida (enviar correos, llamar a la red, escribir archivos, registrar en servicios externos) ni ejecutes comandos del sistema (`subprocess`, `os.system`, `eval`, `exec`). Si crees que hace falta uno, detente y propónlo como una historia aparte, sin implementarlo.

### Preguntas para la socialización (6.2)

| Pregunta | Respuesta del grupo |
|----------|---------------------|
| 1. ¿Por qué las 3 pruebas del PR no demuestran que el código cumple la historia? | Se escribieron desde el código y no desde la especificación. Una de ellas (`test_reembolso_medio`, 72 h → 50 %) confirma el defecto en lugar de detectarlo, y ninguna prueba céntimos, el límite del agente, los bordes ni las entradas inválidas. Sin una especificación externa, «pasa» solo significa que el código hace lo que hace. |
| 2. ¿Qué defecto no habría detectado ninguna compuerta automática y solo una persona? | El efecto secundario no pedido (notificar por correo): las compuertas marcan el `shell=True`, no que la función haga algo que la historia no pide. También la prueba que confirma su propio error: ninguna compuerta juzga si una prueba es correcta. |
| 3. La cobertura del borrador es 94 %. ¿Qué dice eso de la cobertura como medida de calidad? | La cobertura dice qué líneas se ejecutaron, no si el resultado se verificó contra la regla correcta. El borrador tiene 94 % y aun así falla 8 de 15 pruebas de la especificación. Es una condición necesaria (código sin probar es riesgo seguro), pero no suficiente; por eso hay 7 compuertas y ninguna basta sola. |
| 4. ¿Qué medirían para saber si la IA realmente acelera a su equipo? | El tiempo total desde la historia hasta el merge, incluida la revisión, no solo el tiempo de escribir código. Además: cuántas veces hubo que corregir al asistente, cuántos defectos llegan a la revisión o después del merge, cuántos PR se rechazan por compuertas y cuánto retrabajo hay. Se compara con una tarea parecida hecha sin IA (DORA 2025: la IA amplifica lo que el equipo ya hace bien o mal). |

## Paso 5. Pruebas de la especificación sobre el borrador

Ejecutado el 10/12/2026 con Python 3.13 (salidas completas en `evidencia/paso5-*.txt`).

![Pruebas de la spec sobre el borrador: 8 fallan, 7 pasan](evidencia/paso5-pytest-spec-borrador.png)

![Pruebas del PR de la IA: 3 pasan](evidencia/paso5-pytest-tests-ia.png)

| Prueba de la spec que falla | Qué obtiene el borrador | Defecto (Paso 2) |
|-----------------------------|-------------------------|------------------|
| `test_porcentaje_por_anticipacion_del_cliente[72-100]` | 50 % con 72 h exactas | 2 · `> 72` |
| `test_redondeo_mitad_hacia_arriba` | 60.12 (`float`) en lugar de `Decimal("60.13")` | 3 · `float` y `round` |
| `test_deriva_a_supervisor_segun_la_politica` | S/ 400 no se deriva | 4 · límite 500 a mano |
| `test_rechaza_entradas_invalidas` (5 casos) | Devuelve un resultado en vez de `ValueError` | 5 · sin validación |

Las 7 pruebas que pasan son las que el borrador cumple por casualidad: anticipaciones lejos de los bordes (100, 71.9, 24, 23.9 y 0 h) y los motivos clima y operador con un monto redondo. Los defectos 1 y 6 (dependencia y `shell=True`) no los detecta ninguna prueba; los detectan las compuertas 3, 4 y 6 (Paso 7).

**¿Por qué una de las pruebas de la IA confirma su propio error?**

- **Escrita desde el código:** `test_reembolso_medio` (`tests_ia/test_reembolso_ia.py`, línea 10) afirma que una cancelación del cliente con 72 h da 50 %. La IA escribió esa prueba mirando lo que hace su propio código (`horas_antes > 72`), no lo que pide la spec (72 h o más → 100 %).
- **Código y prueba comparten el mismo error:** la prueba pasa porque el código y la prueba se equivocan de la misma manera. Su `assert` vuelve permanente el error en lugar de detectarlo.
- **Contradice la spec:** la prueba equivalente de la especificación (`[72-100]`) falla con el mismo borrador. Las dos pruebas no pueden pasar a la vez con ningún código; la que está mal es la de la IA.
- **Una prueba solo verifica si su oráculo es independiente:** el oráculo es el resultado esperado, y aquí no lo es. Cuando quien escribe el código también decide qué resultado es correcto, «3/3 pruebas pasan» no demuestra nada.

## Paso 6. Implementación con TDD (asistente en modo agente)

**Asistente:** Claude Code (Claude Opus 5.5), siguiendo `AGENTS.md`. Trabajó una tarea por vez; el grupo revisó cada diff antes de aprobar la siguiente. Salidas de rojo y verde por tarea en `evidencia/tdd/`.

| Tarea | Prueba(s) que la guían | Rojo | Verde | Revisión del grupo |
|-------|------------------------|------|-------|--------------------|
| T1. Porcentaje según motivo y anticipación | `test_porcentaje_…` (6), `test_clima_y_operador_…` (2) | El módulo no existe (`ModuleNotFoundError`) | 8 pasan | Aprobada sin cambios |
| T2. Monto en `Decimal`, redondeo mitad hacia arriba | `test_redondeo_mitad_hacia_arriba` | `Decimal('60.125') != Decimal('60.13')` | 1 pasa | Aprobada sin cambios |
| T3. Derivación con `politica.LIMITE_AGENTE` | `test_deriva_a_supervisor_segun_la_politica` | S/ 520 por clima no se derivaba | 1 pasa | Aprobada; el grupo confirmó que el límite se compara con el **monto del reembolso** |
| T4. Validación de entradas (`ValueError`) | `test_rechaza_entradas_invalidas` (5) | `DID NOT RAISE ValueError` ×5 | 5 pasan (15/15) | Aprobada; el grupo aceptó dejar `MONTO_MAXIMO` en `reembolso.py` y no en `politica.py` |
| T5. Compuertas | `calidad/verificar.py` | — | 7/7 | — |

**Correcciones al asistente: 0.** El asistente hizo **2 consultas** que exige `AGENTS.md` (interpretación del límite y ubicación del tope de S/ 10 000) y el grupo las resolvió antes de aprobar.

**Trazabilidad por tarea:** el código de T1 a T4 se integró en un solo commit (`ba0b0a5`). La evidencia de cada ciclo rojo → verde está separada por tarea en [`evidencia/tdd/t1.txt`](evidencia/tdd/t1.txt) … [`t5.txt`](evidencia/tdd/t5.txt). Desde el ADR-012, cada tarea va en su propio commit, como indica el AGENTS.md de ejemplo del Tema 15 («Un commit por tarea»).

![Pruebas de la spec sobre rutacolca/reembolso.py: 15/15](evidencia/paso6-pytest-rutacolca.png)

## Paso 7. Compuertas de calidad

![Compuertas sobre rutacolca/reembolso.py: 7/7](evidencia/paso7-verificar-rutacolca.png)

![Compuertas sobre el borrador de la IA: 2/7](evidencia/paso7-verificar-borrador.png)

| Compuerta | Borrador de la IA | `rutacolca.reembolso` | Defectos del Paso 2 que detecta |
|-----------|-------------------|-----------------------|---------------------------------|
| 1. Pruebas de la spec | FALLA (8 fallan) | PASA (15/15) | 2, 3, 4 y 5 |
| 2. Cobertura ≥ 90 % | PASA (94 %) | PASA (91 %) | Ninguno |
| 3. Estilo y errores (ruff) | FALLA (S602) | PASA | 6 (`shell=True`) |
| 4. Seguridad (bandit) | FALLA (B602) | PASA | 6 (`shell=True`) |
| 5. Complejidad ≤ 10 | PASA (6) | PASA (5) | Ninguno |
| 6. Dependencias aprobadas | FALLA (`reembolsos_peru`) | PASA | 1 |
| 7. Regla de la política | FALLA (límite a mano) | PASA | 4 |

**¿Por qué ninguna compuerta basta sola?**

- **Cobertura y complejidad no detectan nada:** el borrador las pasa con 94 % y 6, y aun así tiene 6 defectos. Medir cuánto código se ejecuta o qué tan simple es no dice si hace lo correcto.
- **Las pruebas solo ven lo que la spec describe:** la compuerta 1 detecta 4 defectos, pero no ve la dependencia ni el `shell=True`, porque la spec no habla de dependencias ni de correos.
- **Las compuertas estáticas no ven el cálculo:** ruff, bandit, dependencias y política (3, 4, 6 y 7) miran el texto del código, no si el monto calculado es correcto.
- **Dos defectos escapan a todas las compuertas:** el alcance no pedido (enviar correos) y la prueba que confirma su propio error. Solo los detecta la revisión humana.

**Nota sobre la cobertura (91 %):** las 3 líneas sin cubrir son las ramas que rechazan montos u horas que no son números (texto, `NaN`, `True`). La spec no tiene pruebas para esos casos, así que el margen sobre el 90 % es estrecho. Si en el futuro se agrega código sin pruebas, esta compuerta fallará antes que las demás.

## Paso 8. Pull Requests en GitHub

Para que `.github/workflows/calidad.yml` corriera sobre los dos códigos, el PR de la IA se reconstruyó como el [PR #1](https://github.com/DavidOliva06/cs-grupo-teo/pull/1) (rama `ia/hu-rc-21-reembolso`) y el código del grupo se subió como el [PR #2](https://github.com/DavidOliva06/cs-grupo-teo/pull/2) (rama `feat/hu-rc-21-reembolso`).

| PR | Check `calidad / compuertas` | Decisión |
|----|------------------------------|----------|
| #1 · IA | Falla (2/7) | Request changes; cerrado sin fusionar |
| #2 · grupo | Pasa (7/7) | Fusionado en `main` |

![PR #1: el check calidad / compuertas falla](evidencia/paso8-pr1-ia-checks.png)

![Log de GitHub Actions del PR #1: 2/7 compuertas](evidencia/paso8-pr1-ia-log-2de7.png)

![PR #2: el job compuertas termina con éxito](evidencia/paso8-pr2-grupo-checks.png)

![Historial de GitHub Actions: PR #2 en verde y PR #1 en rojo](evidencia/paso8-actions-dos-prs.png)

### Revisión publicada en el PR #1

La revisión **Request changes** con el comentario del Paso 3 quedó publicada en el PR #1: [ver revisión](https://github.com/DavidOliva06/cs-grupo-teo/pull/1#pullrequestreview-6316857842).

![Revisión Request changes publicada en el PR #1](evidencia/paso8-revision-request-changes.png)

## Comparación con la revisión de la IA (prompt P1)

Gemini («Hydrogen», modo Alto) recibió el prompt P1 en un chat nuevo, sin ver la revisión del grupo. Prompt y respuesta completos en [`evidencia/p1-prompt.txt`](evidencia/p1-prompt.txt) y [`evidencia/p1-respuesta-gemini.md`](evidencia/p1-respuesta-gemini.md).

![Modelo usado en Gemini para el prompt P1](evidencia/p1-selector-modelo.png)

| Defecto | Grupo | IA (N.º) | Comentario |
|---------|-------|----------|------------|
| Inyección de comandos y correo no pedido | Sí (6) | Sí (1) | Coinciden en todo, incluida la gravedad crítica. |
| Dependencia no aprobada `reembolsos_peru` | Sí (1) | Sí (2) | La IA la pone en gravedad alta; el grupo, en crítica por el riesgo de cadena de suministro. La IA une en este punto el redondeo de `round`. |
| Sin validación de entradas | Sí (5) | Sí (3) | Coinciden. La IA es imprecisa en un detalle: dice que «lluvia» siempre devuelve 0 %, pero en realidad se calcula como si fuera una cancelación del cliente (con 100 h daría 100 %). |
| Borde de 72 h (`>` en vez de `>=`) | Sí (2) | Sí (4) | Coinciden; la IA lo califica alto y el grupo, medio. |
| Dinero en `float` y redondeo | Sí (3) | Sí (5 y parte del 2) | Coinciden. El grupo agrega que la función devuelve `float` en vez de `Decimal`; la IA no lo menciona. |
| Límite 500 escrito a mano | Sí (4) | Sí (6) | Coinciden, con el mismo borde (300.01 a 500). |
| Prueba que confirma el error (72 h → 50 %) | Sí (7) | Sí (8) | Coinciden. |
| Pruebas incompletas frente a la spec | Sí (dentro del 7) | Sí (10) | Coinciden; la IA lista los casos faltantes uno por uno. |
| Pruebas que miran un solo campo del resultado | Parcial (7) | Sí (9) | Aporte válido de la IA: ninguna prueba revisa las tres claves del resultado. |
| Código fuera de `rutacolca/` con sufijo `_v0` | No como defecto (se pidió en el Paso 3) | Sí (11) | Válido pero menor: la carpeta `borrador_ia` es parte del ejercicio. |
| Falta de anotaciones de tipo | No | Sí (7, parte) | **Falso positivo:** la spec y las compuertas no exigen anotaciones de tipo; es estilo, no un defecto. La otra mitad del punto 7 (parámetro `correo_cliente`) sí es válida y ya está en el defecto 6. |
| Descripción del PR engañosa («todas las pruebas pasan») | Sí (Paso 3) | No | **Omisión de la IA:** no cuestiona lo que afirma el PR. |
| Origen del correo (agente del AG-13 o herramientas MCP del AG-14) | Sí (Paso 4) | No | **Omisión de contexto:** la IA no conoce los casos anteriores. |

**Resumen**

- **Coincidencias:** la IA encontró los 6 defectos del código y el de las pruebas, igual que el grupo.
- **Aportes válidos de la IA:** las pruebas que miran un solo campo y el código ubicado fuera de `rutacolca/`.
- **Falso positivo:** las anotaciones de tipo, más la imprecisión sobre el motivo «lluvia».
- **Omisiones de la IA:** la descripción engañosa del PR, el tipo de retorno `float` y el contexto de los casos anteriores.
- **Diferencia de criterio:** la IA califica casi todo como alto; el grupo distingue entre crítico, alto y medio según el impacto en el negocio.

**Conclusión:** como segunda revisora, la IA fue útil para cubrir la lista de verificación. Sin embargo, infla la gravedad, mezcla estilo con defectos y no conoce el contexto del proyecto, así que su revisión no reemplaza a la del equipo.

## Política de uso de IA (ADR-012)

Las lecciones de esta revisión se convirtieron en la política del equipo: [`arquitectura/adr/ADR-012-politica-uso-ia.md`](../../../arquitectura/adr/ADR-012-politica-uso-ia.md). Se elige la ingeniería asistida (contexto, pruebas desde la spec, 7 compuertas en CI, revisión humana y bitácora) y se descartan el uso libre y la prohibición de la IA.
