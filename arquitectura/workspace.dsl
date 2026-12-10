workspace "RutaColca" "Diagramas de contexto, contenedores, componentes, dinámicos y de despliegue del sistema RutaColca (incluye ADR-002, escenario E2)." {

    !identifiers hierarchical

    model {
        turista = person "Turista" "Busca tours, reserva una salida y paga en línea."
        operador = person "Operador de agencia" "Publica tours con fechas y cupos, y registra reservas presenciales."
        guia = person "Guía de turismo" "Recibe el itinerario y la lista del grupo por WhatsApp."
        administrador = person "Administrador" "Aprueba agencias y revisa reportes de ventas."

        rutaColca = softwareSystem "RutaColca" "Plataforma de publicación, reserva y pago de tours del valle del Colca." {
            webTurista = container "Web del turista" "Permite buscar tours, reservar una salida, registrar el boleto turístico y pagar en línea." "React (SPA)"
            portalAgencias = container "Portal de agencias" "Permite publicar tours con fechas y cupos, registrar reservas presenciales sin conexión y sincronizarlas; incluye las funciones del administrador." "React (PWA)"
            api = container "API de RutaColca" "Gestiona tours, salidas, cupos, reservas, pagos, conciliación de cobros pendientes, validación de boletos, notificaciones a guías y reportes de ventas." "Java 21, Spring Boot" {
                # ADR-002: componentes del flujo de reserva y pago (escenario E2)
                reservaController = component "Controlador de reservas" "Recibe las solicitudes de reserva y las consultas del estado del pago." "Spring MVC (@RestController)"
                reservaService = component "Servicio de reservas" "Crea la reserva PAGO_PENDIENTE y su cobro pendiente en una sola transacción; luego confirma la reserva o libera el cupo y publica ReservaConfirmada." "Spring (@Service, @Transactional)"
                validadorBoleto = component "Validador de boletos" "Traduce la validación del boleto al contrato de AUTOCOLCA (patrón Adapter)." "Spring (@Component)"
                moduloPagos = component "Módulo Pagos" "Cobra y consulta el estado de cada cobro con timeout de 5 s, circuit breaker y clave de idempotencia (patrón Strategy: MetodoPago)." "Spring, Resilience4j"
                conciliador = component "Conciliador de pagos" "Cada 1 min, con la pasarela disponible, toma los cobros pendientes, los consulta o reintenta y confirma o libera cada reserva." "Spring (@Scheduled), ShedLock" "ADR-002"
                webhookPagos = component "Receptor de notificaciones de pago" "Recibe el resultado de los cobros que notifica la pasarela y valida su firma HMAC." "Spring MVC (@RestController)" "ADR-002"
                notificadores = component "Notificadores" "Avisan al turista, al guía y a la agencia cuando se confirma una reserva (patrón Observer)." "Spring (@TransactionalEventListener)"
                repositorios = component "Repositorios" "Leen y escriben reservas, cupos y cobros pendientes (outbox)." "Spring Data JPA"
            }
            baseDatos = container "Base de datos" "Almacena agencias, tours, salidas, cupos, reservas, pagos, cobros pendientes (outbox) y estado de validación de boletos." "PostgreSQL 16" "Database"
        }

        pasarela = softwareSystem "Pasarela de pagos" "Procesa pagos con tarjeta y billetera móvil." "Externo"
        whatsapp = softwareSystem "WhatsApp Business" "Entrega mensajes a los guías." "Externo"
        autocolca = softwareSystem "Sistema de AUTOCOLCA" "Emite y valida el boleto turístico del Colca." "Externo"

        # Personas
        turista -> rutaColca.webTurista "Busca y reserva salidas de tour en" "HTTPS"
        turista -> pasarela "Ingresa sus datos de pago en" "HTTPS"
        operador -> rutaColca.portalAgencias "Publica tours y registra reservas en" "HTTPS"
        administrador -> rutaColca.portalAgencias "Aprueba agencias y consulta ventas en" "HTTPS"

        # Entre contenedores
        rutaColca.webTurista -> rutaColca.api "Envía búsquedas, reservas y boletos a" "JSON/HTTPS"
        rutaColca.portalAgencias -> rutaColca.api "Sincroniza tours, reservas y aprobaciones con" "JSON/HTTPS"
        rutaColca.api -> rutaColca.baseDatos "Lee y escribe datos de reservas en" "JDBC"

        # Sistemas externos
        rutaColca.api -> pasarela "Cobra las reservas a través de" "JSON/HTTPS"
        rutaColca.api -> autocolca "Valida los boletos turísticos contra" "JSON/HTTPS"
        rutaColca.api -> whatsapp "Envía itinerarios y listas de grupo a través de" "JSON/HTTPS"
        whatsapp -> guia "Entrega el itinerario y la lista del grupo a"
        pasarela -> rutaColca.api "Notifica el resultado de los cobros a" "JSON/HTTPS (webhook firmado)"

        # Entre componentes de la API (ADR-002, escenario E2)
        rutaColca.webTurista -> rutaColca.api.reservaController "Envía reservas y consulta el estado del pago en" "JSON/HTTPS"
        rutaColca.api.reservaController -> rutaColca.api.reservaService "Delega la reserva y la consulta de estado a"
        rutaColca.api.reservaService -> rutaColca.api.validadorBoleto "Valida el boleto antes de cobrar con"
        rutaColca.api.validadorBoleto -> autocolca "Consulta el boleto turístico en" "JSON/HTTPS"
        rutaColca.api.reservaService -> rutaColca.api.repositorios "Guarda reservas, cupos y cobros pendientes con"
        rutaColca.api.reservaService -> rutaColca.api.moduloPagos "Solicita el cobro con clave de idempotencia a"
        rutaColca.api.reservaService -> rutaColca.api.notificadores "Publica el evento ReservaConfirmada para" "Spring ApplicationEvent"
        rutaColca.api.moduloPagos -> pasarela "Cobra y consulta el estado de los cobros en" "JSON/HTTPS"
        rutaColca.api.conciliador -> rutaColca.api.repositorios "Toma los cobros pendientes (FOR UPDATE SKIP LOCKED) de"
        rutaColca.api.conciliador -> rutaColca.api.moduloPagos "Consulta o reintenta cada cobro pendiente con"
        rutaColca.api.conciliador -> rutaColca.api.reservaService "Aplica el resultado de cada cobro con"
        pasarela -> rutaColca.api.webhookPagos "Notifica el resultado de los cobros a" "JSON/HTTPS (firma HMAC)"
        rutaColca.api.webhookPagos -> rutaColca.api.reservaService "Aplica el resultado notificado con"
        rutaColca.api.repositorios -> rutaColca.baseDatos "Lee y escribe reservas, cupos y cobros pendientes en" "JDBC"
        rutaColca.api.notificadores -> whatsapp "Envía itinerarios y listas de grupo a través de" "JSON/HTTPS"

        # Despliegue
        produccion = deploymentEnvironment "Produccion" {
            celular = deploymentNode "Celular del turista" "Smartphone con el que el turista busca, reserva y paga." "Android / iOS" {
                navegador = deploymentNode "Navegador web" "" "Chrome / Safari" {
                    webTurista = containerInstance rutaColca.webTurista
                }
            }

            tablet = deploymentNode "Tablet de la agencia" "Tablet en la oficina de Chivay, con conexión intermitente." "Android" {
                navegador = deploymentNode "Navegador web" "Guarda reservas presenciales sin conexión y las sincroniza al recuperar la red." "Chrome (PWA, Service Worker + IndexedDB)" {
                    portalAgencias = containerInstance rutaColca.portalAgencias
                }
            }

            cloud = deploymentNode "Proveedor cloud" "Región cloud que aloja el backend de RutaColca." "Cloud con Docker" {
                balanceador = infrastructureNode "Balanceador de carga" "Termina TLS y reparte el tráfico entre las VM de la API; absorbe los picos de julio, agosto y feriados largos." "Load balancer (HTTPS)"

                vmApi = deploymentNode "VM de la API" "Máquina virtual Linux." "Ubuntu 24.04 LTS" {
                    instances 2

                    docker = deploymentNode "Docker" "" "Docker Engine" {
                        api = containerInstance rutaColca.api
                    }
                }

                postgres = deploymentNode "PostgreSQL gestionado" "Servicio de base de datos administrado por el proveedor, con respaldos automáticos." "PostgreSQL 16 (managed)" {
                    baseDatos = containerInstance rutaColca.baseDatos
                }
            }
        }

        # Relaciones de despliegue (fuera del bloque del entorno por usar identificadores jerárquicos)
        produccion.celular.navegador.webTurista -> produccion.cloud.balanceador "Envía búsquedas, reservas y boletos a" "JSON/HTTPS"
        produccion.tablet.navegador.portalAgencias -> produccion.cloud.balanceador "Sincroniza tours, reservas y aprobaciones con" "JSON/HTTPS"
        produccion.cloud.balanceador -> produccion.cloud.vmApi.docker.api "Reparte las solicitudes entre las instancias de" "HTTPS"
    }

    views {
        properties {
            "c4plantuml.tags" "true"
        }

        systemContext rutaColca "Contexto" "Diagrama de contexto del sistema RutaColca (C4 nivel 1)." {
            include *
            include guia
            autoLayout lr
        }

        container rutaColca "Contenedores" "Diagrama de contenedores del sistema RutaColca (C4 nivel 2)." {
            include *
            include guia
            autoLayout lr
        }

        dynamic rutaColca "Dinamico" "Reservar y pagar un tour" {
            turista -> rutaColca.webTurista "Elige una salida, registra su número de boleto y confirma el pago en"
            rutaColca.webTurista -> rutaColca.api "Envía la solicitud de reserva con la salida, el boleto y el medio de pago a"
            rutaColca.api -> autocolca "Valida el número de boleto turístico contra"
            rutaColca.api -> rutaColca.baseDatos "Guarda la reserva PAGO_PENDIENTE, retiene el cupo y registra el cobro pendiente, en una sola transacción, en"
            rutaColca.api -> pasarela "Cobra el monto de la reserva, con la clave de idempotencia, a través de"
            rutaColca.api -> rutaColca.baseDatos "Confirma la reserva y cierra el cobro pendiente en"
            rutaColca.api -> whatsapp "Envía el itinerario y la lista del grupo, un día antes de la salida, a través de"
            whatsapp -> guia "Entrega el itinerario y la lista del grupo a"
            autoLayout lr
        }

        component rutaColca.api "Componentes" "Componentes de la API que intervienen en la reserva y el pago (ADR-002, escenario E2)." {
            include *
            autoLayout lr
        }

        dynamic rutaColca.api "E2-PasarelaCaida" "E2 · La pasarela no responde 15 min: la reserva queda pendiente y se concilia al recuperarse" {
            # Durante la caída
            turista -> rutaColca.webTurista "Confirma el pago de la salida en"
            rutaColca.webTurista -> rutaColca.api.reservaController "Envía la solicitud de reserva a"
            rutaColca.api.reservaController -> rutaColca.api.reservaService "Delega la reserva a"
            rutaColca.api.reservaService -> rutaColca.api.validadorBoleto "Valida el boleto (VIGENTE) antes de cobrar con"
            rutaColca.api.validadorBoleto -> autocolca "Consulta el boleto turístico en"
            rutaColca.api.reservaService -> rutaColca.api.repositorios "En una sola transacción, guarda la reserva PAGO_PENDIENTE, retiene el cupo y registra el cobro pendiente con"
            rutaColca.api.repositorios -> rutaColca.baseDatos "INSERT reserva y cobro_pendiente; UPDATE cupo en"
            rutaColca.api.reservaService -> rutaColca.api.moduloPagos "Solicita el cobro con clave de idempotencia = id de la reserva a"
            rutaColca.api.moduloPagos -> pasarela "Intenta cobrar; sin respuesta en 5 s, corta la espera y abre el circuit breaker en"
            rutaColca.api.reservaController -> rutaColca.webTurista "Responde «Tu pago se está verificando» (202) a"
            # Tras la recuperación (≤ 30 min)
            rutaColca.api.conciliador -> rutaColca.api.repositorios "Cada 1 min, con el circuit breaker semiabierto, toma los cobros pendientes (SKIP LOCKED) de"
            rutaColca.api.conciliador -> rutaColca.api.moduloPagos "Consulta el cobro por su clave de idempotencia (si no existe, lo reintenta) con"
            rutaColca.api.moduloPagos -> pasarela "Consulta el estado del cobro (APROBADO) en"
            rutaColca.api.conciliador -> rutaColca.api.reservaService "Aplica el resultado APROBADO con"
            rutaColca.api.reservaService -> rutaColca.api.repositorios "Confirma la reserva y cierra el cobro pendiente con"
            rutaColca.api.repositorios -> rutaColca.baseDatos "UPDATE reserva = CONFIRMADA y cobro_pendiente = RESUELTO en"
            rutaColca.api.reservaService -> rutaColca.api.notificadores "Publica ReservaConfirmada (AFTER_COMMIT) para"
            rutaColca.webTurista -> rutaColca.api.reservaController "Consulta el estado de la reserva (CONFIRMADA) en"
            autoLayout lr
        }

        deployment rutaColca "Produccion" "Despliegue" "Diagrama de despliegue de RutaColca en el entorno de producción." {
            include *
            exclude "produccion.celular.navegador.webTurista -> produccion.cloud.vmApi.docker.api"
            exclude "produccion.tablet.navegador.portalAgencias -> produccion.cloud.vmApi.docker.api"
            autoLayout lr
        }

        styles {
            element "Element" {
                color #ffffff
            }
            element "Person" {
                shape Person
                background #08427b
            }
            element "Software System" {
                background #1168bd
            }
            element "Container" {
                background #438dd5
            }
            element "Component" {
                background #85bbf0
                color #000000
            }
            element "ADR-002" {
                border dashed
                stroke #0b4884
                strokeWidth 4
            }
            element "Database" {
                shape Cylinder
            }
            element "Externo" {
                background #999999
            }
            element "Deployment Node" {
                background #ffffff
                color #000000
            }
            element "Infrastructure Node" {
                background #ffffff
                color #000000
            }
        }
    }
}