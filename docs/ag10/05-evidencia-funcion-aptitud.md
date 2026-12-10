# AG-10 · Evidencia: función de aptitud con ArchUnit

Opción elegida: **función de aptitud** (más rápida que la prueba de concepto; verifica la estructura del código sin levantar Spring).

Código: `arquitectura/funcion-aptitud/` · Prueba: `src/test/java/com/rutacolca/arquitectura/ReglasArquitecturaE2Test.java`

| Regla | Qué verifica | Por qué importa para el ADR-002 |
|-------|--------------|---------------------------------|
| R1 · ReglaDependencias | `dominio` no depende de `infraestructura`, `api` ni `aplicacion`. | El dominio solo conoce sus puertos (`MetodoPago`, `ValidadorBoleto`, repositorios). |
| R2 | Solo `infraestructura.pago` usa `ClientePasarela`. | Toda llamada a la pasarela pasa por el timeout de 5 s y el circuit breaker. |
| R3 | Solo `ReservaService` y `ConciliadorPagos` invocan `cobrar()`. | El outbox (reserva `PAGO_PENDIENTE` + `cobro_pendiente`) existe antes de cobrar: 0 reservas pagadas perdidas. |
| R4 | Las implementaciones de `MetodoPago` viven en `infraestructura.pago`. | Agregar PayPal es agregar una clase, sin tocar el dominio (E4). |
| R5 | Sin ciclos entre capas. | Mantiene la arquitectura en capas. |

## Cómo ejecutar

```bash
cd arquitectura/funcion-aptitud
mvn test                    # forma estándar
./ejecutar.sh               # salida por regla (5/5 pasan)
./ejecutar.sh violacion     # agrega ReservaRapidaController: fallan R2 y R3
```

## Capturas

![Reglas de arquitectura](evidencia/01-reglas-arquitectura.png)

![Ejecución con el diseño del ADR-002: 5/5](evidencia/02-ejecucion-verde.png)

![Ejecución con el atajo que cobra sin outbox: fallan R2 y R3](evidencia/03-ejecucion-roja.png)

> Las capturas se generaron con ArchUnit compilado desde su código fuente (1.6.0-SNAPSHOT), porque en el entorno donde se hicieron no había acceso a Maven Central. El `pom.xml` usa ArchUnit 1.4.1; si Maven no la encuentra, usen la última versión publicada.
