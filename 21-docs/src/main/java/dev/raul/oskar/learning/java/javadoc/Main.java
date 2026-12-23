package dev.raul.oskar.learning.java.javadoc;

import java.util.Map;

/**
 * Recorrido de la lección {@code javadoc}: la API documentada en uso. El HTML se genera en {@code JavadocTest}.
 */
public final class Main {

    private Main() {
    }

    /**
     * Corre el recorrido.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        Catalog catalog = new Catalog(Map.of("CAF-0001", new Price(12_000, Price.DEFAULT_CURRENCY)));
        System.out.println("CAF-0001 con IVA: " + catalog.withVat("CAF-0001") + " centavos");
        System.out.println("Genera el HTML: ./mvnw -f 21-docs/pom.xml test -Dtest='JavadocTest'");
    }
}
