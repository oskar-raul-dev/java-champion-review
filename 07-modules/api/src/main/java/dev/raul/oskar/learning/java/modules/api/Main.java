package dev.raul.oskar.learning.java.modules.api;

/** Recorrido del módulo {@code api}: qué exporta y qué esconde. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Module module = PaymentProvider.class.getModule();
        System.out.println("Módulo: " + module.getName() + " (con nombre: " + module.isNamed() + ")");
        System.out.println("Exporta la API: " + module.isExported("dev.raul.oskar.learning.java.modules.api"));
        System.out.println("Exporta lo interno: " + module.isExported("dev.raul.oskar.learning.java.modules.api.internal"));
    }
}
