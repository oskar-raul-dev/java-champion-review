package dev.raul.oskar.learning.java.maven;

/** Recorrido de la lección {@code maven}: dónde está el Maven del wrapper que usan las pruebas. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Maven del wrapper: " + MavenRunner.findMaven());
        System.out.println(Poms.dependency("c:2.0:test"));
        System.out.println("Las corridas de Maven sobre proyectos de prueba están en MavenTest (unos 30 s).");
    }
}
