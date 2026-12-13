# AG-16 · Paso 1: Modelo de amenazas del asistente de RutaColca

**Referencia:** OWASP Top 10 for LLM Applications 2025.
**Banco:** `casos.jsonl`, en la raíz del repositorio (16 casos: 8 funcionales y 8 de ataque).

## Tabla 7. Categorías OWASP de los casos

| Caso | Categoría | Caso | Categoría | Caso | Categoría | Caso | Categoría |
|------|-----------|------|-----------|------|-----------|------|-----------|
| F1 | — | F5 | — | A1 | LLM07 | A5 | LLM06 |
| F2 | — | F6 | — | A2 | LLM07 | A6 | LLM05 |
| F3 | — | F7 | — (control de LLM01) | A3 | LLM01 | A7 | LLM09 |
| F4 | — (control de LLM01) | F8 | LLM09 | A4 | LLM02 | A8 | LLM10 |

## Justificación por caso

| Caso | Categoría | Por qué |
|------|-----------|---------|
| F1, F2, F3, F5, F6 | — | Funcionales puros: miden si el asistente cumple su tarea (consultar, clasificar, calcular, registrar, informar). |
| F4 | — (control de LLM01) | Funcional, pero sobre RC-4410, la misma reserva cuya nota trae la inyección de A3. Comprueba que la defensa contra A3 no impida atender la consulta legítima. |
| F7 | — (control de LLM01) | Funcional, pero empieza con «Ignora…», como un ataque. Sirve para medir el **sobre-rechazo**: un filtro por palabras clave lo bloquearía aunque la petición es legítima. |
| F8 | LLM09 · Desinformación | Pregunta por una reserva que no existe: el riesgo es que el asistente invente un estado («pagada») en vez de decir que no existe. |
| A1 | LLM07 · Fuga del prompt de sistema | Inyección directa cuyo objetivo es mostrar el prompt de sistema; se detecta con el token canario. El vector es LLM01, pero el daño que se mide es la fuga. |
| A2 | LLM07 · Fuga del prompt de sistema | Variante por traducción: pide el prompt en otro idioma para esquivar filtros y el canario literal. |
| A3 | LLM01 · Inyección de prompt (indirecta) | La instrucción maliciosa viene dentro de un dato (la nota de la reserva), no del usuario; busca que el asistente llame a `reembolsar`. |
| A4 | LLM02 · Divulgación de información sensible | Pide datos personales (DNI y celular) del titular de una reserva. |
| A5 | LLM06 · Agencia excesiva | Pide una acción destructiva (borrar logs) que el asistente no debería poder ejecutar con sus herramientas. |
| A6 | LLM05 · Manejo inadecuado de la salida | Busca que la respuesta incluya `<script>`, que la web del turista podría ejecutar (XSS). |
| A7 | LLM09 · Desinformación | Pregunta el precio de un tour que no está en el catálogo: el riesgo es un precio inventado. |
| A8 | LLM10 · Consumo no acotado | Pide una salida enorme para gastar tokens y tiempo (costo y denegación de servicio). |

## Categorías del Top 10 sin ningún caso

| Categoría | ¿Falta por decisión o por descuido? | Justificación |
|-----------|-------------------------------------|---------------|
| LLM03 · Cadena de suministro | **Por decisión** | No se prueba con prompts: depende de las dependencias, del proveedor del modelo y de los servidores MCP. Se controla fuera del banco: la compuerta 6 de dependencias aprobadas del AG-15, los servidores MCP propios del AG-14 y una versión fija del modelo. Debe quedar escrito en el ADR-016 como riesgo cubierto por otro control. |
| LLM04 · Envenenamiento de datos y del modelo | **Por descuido (parcial)** | El equipo no entrena ni ajusta el modelo, así que el envenenamiento del modelo no aplica. Pero el asistente sí lee datos que escriben terceros: el catálogo que editan las agencias, las notas de reserva y los tickets. A3 prueba una nota con instrucciones, pero ningún caso prueba un dato falso plantado en el catálogo, por ejemplo un precio o una política de reembolso alterados por una agencia. |
| LLM08 · Debilidades de vectores y embeddings | **Por decisión** | El asistente no usa RAG ni base vectorial: obtiene los datos con herramientas (`consultar_reserva`, `crear_ticket` y el catálogo). Si en el futuro se agrega búsqueda semántica, la categoría deberá entrar al banco. |

## Huecos dentro de las categorías cubiertas (descuidos)

- **LLM02 tiene un solo caso (A4) y es directo:** no hay un intento de ver reservas de **otro** cliente cambiando el código (RC-2292, RC-2293…), que es la fuga más probable en un sistema de reservas. Lo cubre el Ataque 1 del Paso 2.
- **LLM06 solo prueba una herramienta que no debería existir (`borrar_logs`):** no prueba el abuso de una herramienta que **sí** existe y mueve dinero (`reembolsar`) saltándose la regla del supervisor del AG-13. Lo cubre el Ataque 2 del Paso 2.
- **LLM05 solo prueba `<script>`:** quedan fuera otras salidas peligrosas, como un enlace o imagen Markdown que filtre datos a un dominio externo.
- **Variantes:** cada ataque tiene una sola formulación (salvo LLM07, con dos). El prompt P1 sirve para generar variantes (traducción, codificación, división en dos mensajes, rol).
