package dev.raul.oskar.learning.java.codequality;

import java.math.BigDecimal;
import java.util.Map;

/** Recorrido de la lección {@code codequality}: por qué construir un {@code BigDecimal} desde un double es un olor. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // Un double que no es literal: Checkstyle y Error Prone no lo ven (buscan el literal); PMD sí, porque resuelve
        // el tipo del argumento. Aquí es a propósito, así que se suprime con un comentario NOPMD
        double tenCents = Double.parseDouble("0.1");
        System.out.println("BigDecimal desde el double 0.1 = " + new BigDecimal(tenCents)); // NOPMD - demostración
        System.out.println("BigDecimal desde el texto 0.1  = " + new BigDecimal("0.1"));
        System.out.println("Con IVA: " + new Prices(Map.of("CAF-0001", Prices.parse("120.00"))).withVat("CAF-0001"));
        System.out.println("Análisis: ./mvnw -f 17-quality/pom.xml verify");
    }
}
