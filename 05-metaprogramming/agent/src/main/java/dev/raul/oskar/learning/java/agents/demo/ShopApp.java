package dev.raul.oskar.learning.java.agents.demo;

import java.util.concurrent.TimeUnit;

/**
 * Programa de prueba para el agente. Modos: {@code run} (calcula un total y termina), {@code wait} (anuncia su PID,
 * espera a que le carguen un agente y sigue llamando a {@code Shop}), {@code size} (mide objetos con la
 * {@code Instrumentation} del agente) y {@code redefine} (cambia {@code Shop} en caliente).
 */
public final class ShopApp {

    private ShopApp() {
    }

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "run";
        Shop shop = new Shop();
        switch (mode) {
            case "run" -> System.out.println("main: total " + shop.total("CAF-0001", "TAZ-0001", "CAF-0002"));
            case "size" -> {
                var inst = dev.raul.oskar.learning.java.agents.CountingAgent.instrumentation;
                System.out.println("tamaño de Object: " + inst.getObjectSize(new Object()));
                System.out.println("tamaño de long[10]: " + inst.getObjectSize(new long[10]));
                System.out.println("tamaño de Shop: " + inst.getObjectSize(shop));
            }
            case "wait" -> {
                System.out.println("shop pid=" + ProcessHandle.current().pid() + " listo");
                for (int i = 0; i < 300; i++) {           // unos 30 s como máximo
                    shop.total("CAF-0001");
                    System.out.println("versión " + shop.version());
                    TimeUnit.MILLISECONDS.sleep(100);
                    if (System.getProperty("shop.stop") != null || i == 299) {
                        break;
                    }
                }
            }
            case "redefine" -> {
                // redefinir: reemplazar los bytes de una clase ya cargada (lo que hace el hot swap de un depurador)
                var inst = dev.raul.oskar.learning.java.agents.CountingAgent.instrumentation;
                System.out.println("antes: " + shop.version());
                byte[] v2 = java.nio.file.Files.readAllBytes(java.nio.file.Path.of(args[1]));
                inst.redefineClasses(new java.lang.instrument.ClassDefinition(Shop.class, v2));
                System.out.println("después: " + shop.version() + " (el mismo objeto)");
                byte[] withNewMethod = java.nio.file.Files.readAllBytes(java.nio.file.Path.of(args[2]));
                try {
                    inst.redefineClasses(new java.lang.instrument.ClassDefinition(Shop.class, withNewMethod));
                } catch (UnsupportedOperationException e) {
                    System.out.println("no se puede: " + e.getMessage());
                }
            }
            default -> throw new IllegalArgumentException(mode);
        }
    }
}
