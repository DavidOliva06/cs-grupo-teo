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

<!-- Paso 3 (decisión y comentario de revisión) y comparación con la revisión de la IA (P1): se agregan en los siguientes pasos. -->
