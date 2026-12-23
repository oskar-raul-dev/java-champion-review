package dev.raul.oskar.learning.java.modules.impl;

/** Recorrido del módulo {@code impl}: provee servicios sin exportar sus paquetes. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Module module = CardProvider.class.getModule();
        System.out.println("Módulo: " + module.getName() + "; exporta su paquete: "
                + module.isExported(CardProvider.class.getPackageName()));
        System.out.println("Comisión de tarjeta sobre 1,000.00: " + new CardProvider().feeCents(100_000) + " centavos");
    }
}
