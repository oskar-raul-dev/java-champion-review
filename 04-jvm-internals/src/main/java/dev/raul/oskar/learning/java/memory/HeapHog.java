package dev.raul.oskar.learning.java.memory;

import java.util.ArrayList;
import java.util.List;

/**
 * Programa que se corre en una JVM aparte con poco heap para provocar un {@code OutOfMemoryError} de verdad (sin
 * tumbar la JVM de las pruebas). Imprime el mensaje del error, que dice de qué área se trata.
 */
public final class HeapHog {

    private HeapHog() {
    }

    public static void main(String[] args) {
        List<byte[]> retained = new ArrayList<>();
        try {
            while (true) {
                retained.add(new byte[1024 * 1024]);
            }
        } catch (OutOfMemoryError e) {
            int count = retained.size();
            retained.clear(); // liberar antes de imprimir
            System.out.println("OOM tras " + count + " MB: " + e.getMessage());
        }
    }
}
