# Revisión cruzada · Modelo C4 de RutaColca

**Grupo revisado:** Grupo N.º __
**Grupo revisor:** Grupo N.º __ · Revisor: ________
**Insumo:** `workspace.dsl` (contexto, contenedores) y exportaciones C4-PlantUML / Mermaid
**Criterio aplicado:** Lista de revisión del Anexo A (c4model.com/diagrams/checklist), con apoyo del prompt P5 adaptado (ver `bitacora-ia.md`). Cada hallazgo de la IA se verificó contra el DSL antes de registrarlo.

## 1. Hallazgos del revisor

| N.º | Hallazgo | Elemento o relación | Gravedad | Corrección sugerida |
|-----|----------|---------------------|----------|---------------------|
| 1 | Los diagramas C4-PlantUML no coinciden con el DSL: falta la relación Turista → Pasarela, las etiquetas cambian ("Procesa los cobros en" frente a "Cobra las reservas a través de") y el sistema externo se llama "WhatsApp Business API" en lugar de "WhatsApp Business". Indica que no se exportaron del modelo. | Exportación E6 (niveles 1 y 2) | Alta | Regenerar los `.puml` y `.mmd` con `structurizr.sh export` desde el mismo `workspace.dsl`. |
| 2 | La relación "Base de Datos Local → API Backend" presenta a un almacén de datos como iniciador de la sincronización. Un almacén no ejecuta lógica; quien sincroniza es el Service Worker del Portal de Agencias. | `baseDatosLocal -> apiBackend` (ContenedoresReto) | Alta | Eliminar esa relación y mantener `portalAgencia -> apiBackend "Sincroniza las reservas pendientes con" "JSON/HTTPS"`. |
| 3 | Falta la vista dinámica «Reservar y pagar un tour» exigida en la Parte A. | Vista `dynamic ruta "Dinamico"` | Alta | Agregar la vista con pasos numerados y definir si el boleto se valida antes o después del cobro. |
| 4 | La tecnología del contenedor local es ambigua ("IndexedDB / LocalStorage"). Son mecanismos distintos y LocalStorage no es adecuado para registros estructurados. | Contenedor `baseDatosLocal` | Media | Declarar una sola tecnología: `IndexedDB`. |
| 5 | Se sugiere incluir al Guía de turismo como usuario del Portal de Agencias para que consulte su lista. | Persona `guia` | Media | Agregar `guia -> portalAgencia`. |
| 6 | Los estilos no son los de la plantilla del Anexo B y no se define el estilo "Container". | Bloque `styles` | Baja | Restituir los estilos de la plantilla, incluido `element "Container"`. |

## 2. Registro de hallazgos (Tabla 7)

| N.º | Hallazgo | ¿Lo aceptamos? | Motivo |
|-----|----------|----------------|--------|
| 1 | Exportaciones no generadas desde el DSL | Sí | Contradice la regla "el modelo es la fuente única"; el rubro "Dinámico y notación" exige exportar desde el modelo. |
| 2 | Almacén de datos como origen de la sincronización | Sí | En C4 la flecha parte de quien inicia la comunicación; un almacén de datos no inicia llamadas. |
| 3 | Falta la vista dinámica | Sí | Es entregable obligatorio de la Parte A (Paso 4). |
| 4 | Tecnología ambigua del almacén local | Sí | La lista de revisión exige que cada contenedor indique su tecnología de forma inequívoca. |
| 5 | Guía como usuario del portal | No | HU-04 y el caso establecen que el guía no usa la plataforma; solo recibe información por WhatsApp. Aceptarlo inventaría un requisito. |
| 6 | Estilos distintos a la plantilla | Sí | Cambio menor que uniformiza la notación con la usada en clase. |

## 3. Cambios aplicados al modelo

- Se regeneraron las exportaciones con la Structurizr CLI (hallazgo 1).
- Se corrigió el origen de la sincronización y la tecnología del almacén local en `ContenedoresReto` (hallazgos 2 y 4).
- Se agregó la vista dinámica «Reservar y pagar un tour» (hallazgo 3).
- Se restituyeron los estilos de la plantilla (hallazgo 6).
