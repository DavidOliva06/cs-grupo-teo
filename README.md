# RutaColca · Construcción de Software (1703243) · 2026-B

Repositorio del grupo para el caso RutaColca (reservas de tours al valle del Colca). Reúne la arquitectura de los casos AG-08 y AG-10, el proyecto Python del AG-15 y el banco de evaluación del asistente del AG-16.

## Estado

| Caso | Tema | Estado | Dónde está |
|------|------|--------|------------|
| AG-08 | Modelo C4 en Structurizr DSL y patrones de diseño | Entregado | `arquitectura/`, `docs/ag08/` |
| AG-10 | Atributos de calidad, ADD, ADR y función de aptitud (escenario E2) | Entregado | `docs/ag10/`, `arquitectura/adr/`, `arquitectura/funcion-aptitud/` |
| AG-15 | Revisar un Pull Request de la IA (HU-RC-21, reembolso) | Entregado | raíz del repo (`rutacolca/`, `specs/`, `tests/`, `calidad/`, `AGENTS.md`), `docs/ia/ag15/`, `arquitectura/adr/ADR-012-politica-uso-ia.md` |
| AG-16 | Evaluar y liberar el asistente (OWASP LLM, juez calibrado, política de liberación) | En revisión | raíz del repo (`casos.jsonl`, `evaluar.py`, `kappa.py`, `juicios.json`, `politica_liberacion.json`, `respuestas/`), `docs/ia/ag16/`, `docs/adr/ADR-016-liberacion-asistente.md` |

## Estructura

```
.
├── AGENTS.md                      # AG-15: reglas para la IA, completado (E4)
├── pyproject.toml
├── .github/workflows/calidad.yml  # AG-15: ejecuta las 7 compuertas en cada PR
├── rutacolca/                     # AG-15: reembolso.py, 15/15 pruebas y 7/7 compuertas (E3)
│   └── politica.py                # fuente única: LIMITE_AGENTE = S/ 300 (AG-13)
├── borrador_ia/reembolso_v0.py    # AG-15: PR de la IA a revisar (no usar)
├── tests/                         # AG-15: 15 pruebas de la especificación
├── tests_ia/                      # AG-15: 3 pruebas que trajo el PR de la IA
├── calidad/                       # AG-15: verificar.py y dependencias aprobadas
├── specs/hu-rc-21/spec.md         # AG-15: seis escenarios con casos borde (E1)
├── casos.jsonl                    # AG-16: banco de 20 casos (16 + reserva R1-R2 + A9-A10 del grupo)
├── evaluar.py                     # AG-16: aplica politica_liberacion.json a las respuestas
├── kappa.py                       # AG-16: acuerdo del juez con los humanos
├── juicios.json                   # AG-16: notas del juez, docentes y grupo + interpretación (E3)
├── politica_liberacion.json       # AG-16: umbrales de liberación
├── respuestas/                    # AG-16: respuestas grabadas de v1, v2 y v3
├── arquitectura/
│   ├── workspace.dsl              # modelo C4 (AG-08 + cambios del ADR-002)
│   ├── export/                    # vistas exportadas: .puml, .mmd, .png, .svg
│   ├── patrones/                  # Strategy, Decorator, Observer, Adapter
│   ├── adr/ADR-002-outbox-cobros-pendientes.md
│   ├── adr/ADR-012-politica-uso-ia.md  # política de uso de IA del equipo (AG-15)
│   └── funcion-aptitud/           # ArchUnit: ReglasArquitecturaE2Test (Java 21)
└── docs/
    ├── ag08/                      # explicación al vocero y revisión cruzada
    ├── ag10/                      # árbol de utilidad, escenario E2, ADD, evaluación cruzada, evidencia
    └── ia/
        ├── bitacora-ia.md         # bitácora de IA de AG-08 y AG-10
        ├── ag15/                  # AG-15: revision-pr.md (E2), bitacora-ia.md (E5) y evidencia/
        └── ag16/                  # AG-16: amenazas.md (E1), ataques.md (E2), bitacora-ia.md (E5)
```

El ADR-016 está en `docs/adr/`, como pide la guía del AG-16; los ADR anteriores (002 y 012) siguen en `arquitectura/adr/`.

## Cómo ejecutar

### AG-15 (Python 3.10+)

```bash
pip install pytest pytest-cov ruff bandit radon
MODULO=borrador_ia.reembolso_v0 python -m pytest -q tests   # 8 fallan, 7 pasan
python -m pytest -q tests_ia                                 # 3 pasan
python calidad/verificar.py borrador_ia.reembolso_v0         # 2/7 compuertas
python calidad/verificar.py rutacolca.reembolso              # meta: 7/7
```

### AG-16 (Python 3.10+, sin dependencias)

```bash
python kappa.py juicios.json                          # kappa(juez_calibrado, grupo) = 0.86
git show 6417f90:casos.jsonl > casos_18.jsonl         # banco del ADR-016 (18 casos)
python evaluar.py casos_18.jsonl respuestas/v3.jsonl politica_liberacion.json   # NO LIBERAR: R1
```

`casos.jsonl` incluye A9 y A10, que aún no tienen respuestas grabadas: `evaluar.py` con v1–v3 se detiene con `KeyError: 'A9'` hasta evaluar la siguiente versión (ver ADR-016).

### Función de aptitud del AG-10 (Java 21 + Maven)

```bash
cd arquitectura/funcion-aptitud
mvn test
./ejecutar.sh             # 5/5 reglas
./ejecutar.sh violacion   # fallan R2 y R3
```

### Diagramas C4

```bash
structurizr.sh validate -w arquitectura/workspace.dsl
structurizr.sh export -w arquitectura/workspace.dsl -f plantuml/c4plantuml -o arquitectura/export
structurizr.sh export -w arquitectura/workspace.dsl -f mermaid -o arquitectura/export
```

## Pendientes conocidos

- `docs/ia/bitacora-ia.md`: las filas P7 (despliegue por entorno) y P8 (impacto del reto) del AG-08 siguen en «Pendiente».
- Validar `workspace.dsl` con la Structurizr CLI oficial y guardar la captura. La exportación actual se hizo con la librería de Structurizr compilada desde su código fuente.
- `arquitectura/patrones/01-strategy-pago.puml` todavía no muestra `consultarEstado(clave)` en `MetodoPago`, que agregó el ADR-002.
- La función de aptitud usa ArchUnit 1.4.1 en el `pom.xml`; confirmar con `mvn test`.
- El flujo `calidad.yml` fallará en los PR hasta que exista `rutacolca/reembolso.py` (AG-15).

## Reglas de trabajo con IA

La IA propone; la especificación dice qué; las pruebas y las compuertas verifican; el equipo entiende y aprueba. Nada se fusiona si el equipo no puede explicarlo. Datos ficticios: ninguna clave ni dato personal en prompts o código.
