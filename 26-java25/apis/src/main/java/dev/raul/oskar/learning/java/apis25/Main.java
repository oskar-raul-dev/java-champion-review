package dev.raul.oskar.learning.java.apis25;

import java.util.List;

/** Recorrido de la lección {@code apis25} (JDK 25, con preview). */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Lotes de 3: " + GatherersDemo.batches(List.of("O1", "O2", "O3", "O4", "O5"), 3));
        System.out.println("Total acumulado: " + GatherersDemo.runningTotal(List.of(5, 3, 8)));
        System.out.println("Clase generada con la ClassFile API devuelve: " + ClassFiles.callGenerated(12_000));
        System.out.println(Stable.catalog() + " (cargado " + Stable.LOADS.get() + " vez)");
        System.out.println("ML-KEM ida y vuelta: " + Crypto25.kemRoundTrip());
    }
}
