package dev.raul.oskar.learning.java.coverage;

/**
 * Recorrido de la lección {@code coverage}. JaCoCo mide al correr las pruebas con Maven; {@code CoverageTest} usa su
 * API para instrumentar y analizar en memoria.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Discounts.Coupon tenPercent = new Discounts.Coupon("BIEN10", 10);
        System.out.println("apply(200000, VIP, 10 %) = " + Discounts.apply(200_000, true, tenPercent));
        System.out.println("Reporte: ./mvnw -f 17-quality/pom.xml verify y abre target/site/jacoco/index.html");
    }
}
