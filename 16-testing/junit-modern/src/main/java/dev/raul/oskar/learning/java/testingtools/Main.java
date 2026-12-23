package dev.raul.oskar.learning.java.testingtools;

import java.util.Arrays;

/** Recorrido de la lección {@code testingtools}: las piezas que las pruebas ponen a prueba con cada herramienta. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Split.evenly(1000, 3) = " + Arrays.toString(Split.evenly(1000, 3)));
        System.out.println("Split.naive(1000, 3)  = " + Arrays.toString(Split.naive(1000, 3)) + " (inventa un centavo)");
        System.out.println("Las herramientas (jqwik, WireMock, Testcontainers, Awaitility, ArchUnit) están en TestingtoolsTest");
    }
}
