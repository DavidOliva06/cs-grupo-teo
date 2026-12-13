# AGENTS.md · RutaColca

## Proyecto
Plataforma de reservas de tours al valle del Colca. Python 3.12. Paquete `rutacolca/`.
Las reglas de negocio compartidas están en `rutacolca/politica.py` (fuente única, acordada en el AG-13).

## Cómo trabajar
1. Antes de escribir código, lee en este orden: la especificación de la historia (`specs/<historia>/spec.md`),
   `rutacolca/politica.py`, las pruebas de `tests/` y este archivo.
2. Trabaja **una tarea a la vez** y en ciclos de TDD:
   1. Elige la siguiente prueba de `tests/` que falla (o escribe una nueva **a partir de la spec**, nunca a partir del código).
   2. Ejecútala y confirma que falla por la razón esperada (rojo).
   3. Escribe el código mínimo para que pase (verde).
   4. Refactoriza sin cambiar el comportamiento y vuelve a ejecutar todas las pruebas.
3. Al terminar cada tarea, muestra el diff y explica en 2 o 3 líneas qué cambiaste y por qué. Espera la aprobación del equipo antes de seguir.
4. Si la spec es ambigua o contradice una prueba, **detente y pregunta**; no elijas una interpretación por tu cuenta.
5. Escribe solo lo que pide la historia. El código nuevo va en `rutacolca/`, nunca en `borrador_ia/`.

## Compuertas obligatorias
Antes de proponer un cambio o abrir un Pull Request, estos comandos deben pasar:

```bash
python -m pytest -q tests                       # 15/15 pruebas de la especificación
python calidad/verificar.py rutacolca.reembolso # 7/7 compuertas (pruebas, cobertura ≥ 90 %, ruff, bandit,
                                                # complejidad ≤ 10, dependencias aprobadas, regla de la política)
```

El flujo `.github/workflows/calidad.yml` ejecuta las mismas compuertas en cada Pull Request; no lo desactives ni lo modifiques.

## Prohibido
1. **Agregar dependencias** que no sean de la biblioteca estándar o no estén en `calidad/dependencias_aprobadas.txt`, y usar `try/except ImportError` para cambiar de implementación en silencio. Si crees que hace falta un paquete, pídelo; no lo instales.
2. **Agregar efectos secundarios que la historia no pide** (enviar correos, llamar a la red, escribir archivos, registrar en servicios externos) y **ejecutar comandos del sistema** (`subprocess`, `os.system`, `shell=True`, `eval`, `exec`). Si crees que hace falta uno, propónlo como una historia aparte, sin implementarlo.
3. **Usar `float` para dinero.** Los montos se reciben y se calculan como `Decimal` (convirtiendo con `Decimal(str(valor))`) y se redondean con `quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)`; nunca con `round()`.
4. **Escribir a mano reglas de la política** (límites, porcentajes compartidos, motivos válidos). Usa `politica.LIMITE_AGENTE` y `politica.MOTIVOS`; si una regla no está en `politica.py`, pregunta antes de crearla.
5. **Modificar, borrar o debilitar las pruebas de `tests/` o los criterios de `spec.md`** para que el código pase, y escribir pruebas que copien lo que el código ya hace. Las pruebas salen de la spec.
6. **Omitir la validación de entradas.** Toda entrada fuera de lo que la spec permite se rechaza con `ValueError` y un mensaje claro; nunca se calcula un resultado con datos inválidos.
7. **Reinterpretar los bordes de la spec.** «72 h o más» es `>= 72`; «de 24 h a menos de 72 h» es `24 <= horas < 72`. Cada borde debe tener una prueba.
8. **Incluir claves, tokens o datos personales** en el código, en las pruebas o en los prompts. Usa datos ficticios.

## Política del equipo
Este archivo aplica la política de uso de IA de `arquitectura/adr/ADR-012-politica-uso-ia.md`: contexto obligatorio, pruebas desde la spec, compuertas en CI, revisión humana y registro en la bitácora de la actividad.

## Definición de terminado
- 15/15 pruebas de `tests/` y 7/7 compuertas de `calidad/verificar.py`.
- Cada línea nueva la puede explicar el equipo; si no, no se fusiona.
- El Pull Request describe qué pruebas y compuertas pasan, con su salida, sin afirmaciones genéricas como «todo funciona».
- El uso del asistente queda registrado en la bitácora de IA (prompt, correcciones y tiempo).
