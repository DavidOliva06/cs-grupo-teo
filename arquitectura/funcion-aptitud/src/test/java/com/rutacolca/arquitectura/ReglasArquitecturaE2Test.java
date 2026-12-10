package com.rutacolca.arquitectura;

import com.rutacolca.dominio.pago.MetodoPago;
import com.rutacolca.infraestructura.pago.ClientePasarela;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;
import org.junit.Test;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleName;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Funciones de aptitud del ADR-002 (escenario E2 · Disponibilidad).
 * Si alguien rompe una regla de la arquitectura, el build falla.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ReglasArquitecturaE2Test {

    private static JavaClasses clases;

    @BeforeClass
    public static void importar() {
        clases = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.rutacolca");
    }

    /** R1 · ReglaDependencias: el dominio no conoce a la infraestructura, a la API ni a la aplicación. */
    @Test
    public void r1_dominio_no_depende_de_capas_externas() {
        ArchRule regla = noClasses().that().resideInAPackage("..dominio..")
                .should().dependOnClassesThat().resideInAnyPackage("..infraestructura..", "..api..", "..aplicacion..")
                .because("el dominio solo depende de sus puertos (ReglaDependencias)");
        regla.check(clases);
    }

    /** R2 · Solo el Módulo Pagos habla con la pasarela (ahí viven el timeout y el circuit breaker). */
    @Test
    public void r2_solo_el_modulo_pagos_usa_el_cliente_de_la_pasarela() {
        ArchRule regla = noClasses().that().resideOutsideOfPackage("..infraestructura.pago..")
                .should().dependOnClassesThat().areAssignableTo(ClientePasarela.class)
                .because("toda llamada a la pasarela debe pasar por el timeout de 5 s y el circuit breaker (ADR-002)");
        regla.check(clases);
    }

    /** R3 · Solo ReservaService y ConciliadorPagos cobran: así siempre existe el registro del outbox antes del cobro. */
    @Test
    public void r3_solo_reservaService_y_conciliador_invocan_cobrar() {
        ArchRule regla = methods().that().haveName("cobrar")
                .and().areDeclaredInClassesThat().areAssignableTo(MetodoPago.class)
                .should().onlyBeCalled().byClassesThat(simpleName("ReservaService").or(simpleName("ConciliadorPagos")))
                .because("un cobro sin reserva PAGO_PENDIENTE y cobro_pendiente previos se perdería si cae la pasarela (E2: 0 reservas pagadas perdidas)");
        regla.check(clases);
    }

    /** R4 · Las estrategias de pago (Strategy) se implementan en la infraestructura. */
    @Test
    public void r4_las_estrategias_de_pago_viven_en_infraestructura_pago() {
        ArchRule regla = classes().that().implement(MetodoPago.class)
                .should().resideInAPackage("..infraestructura.pago..")
                .because("agregar PayPal debe ser agregar una clase en infraestructura.pago, sin tocar el dominio (E4)");
        regla.check(clases);
    }

    /** R5 · No hay ciclos entre capas. */
    @Test
    public void r5_sin_ciclos_entre_capas() {
        ArchRule regla = slices().matching("com.rutacolca.(*)..")
                .should().beFreeOfCycles();
        regla.check(clases);
    }
}
