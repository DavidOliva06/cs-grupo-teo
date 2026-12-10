package com.rutacolca.arquitectura;

import org.junit.runner.Description;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;
import org.junit.runner.notification.RunListener;

/** Ejecuta las funciones de aptitud e imprime el resultado de cada regla. */
public class Ejecutor {
    public static void main(String[] args) {
        JUnitCore junit = new JUnitCore();
        junit.addListener(new RunListener() {
            private boolean fallo;
            @Override public void testStarted(Description d) { fallo = false; }
            @Override public void testFailure(Failure f) {
                fallo = true;
                System.out.println("  ✘ " + f.getDescription().getMethodName());
                String msg = f.getMessage();
                for (String linea : msg.split("\n")) {
                    System.out.println("      " + linea);
                }
            }
            @Override public void testFinished(Description d) {
                if (!fallo) System.out.println("  ✔ " + d.getMethodName());
            }
        });
        System.out.println("ReglasArquitecturaE2Test (ArchUnit) — funciones de aptitud del ADR-002");
        Result r = junit.run(ReglasArquitecturaE2Test.class);
        System.out.println();
        System.out.println("Pruebas: " + r.getRunCount() + "  Exitosas: " + (r.getRunCount() - r.getFailureCount())
                + "  Fallidas: " + r.getFailureCount() + "  Tiempo: " + r.getRunTime() + " ms");
        System.out.println(r.wasSuccessful() ? "BUILD SUCCESS" : "BUILD FAILURE");
        System.exit(r.wasSuccessful() ? 0 : 1);
    }
}
