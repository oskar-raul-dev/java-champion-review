package dev.raul.oskar.learning.java.resilience;

import java.time.Duration;

/** Recorrido de la lección {@code resilience}: un proveedor mudo con y sin timeout, y la caída en cascada. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        try (var blackHole = new Timeouts.BlackHole()) {
            long start = System.nanoTime();
            try {
                Timeouts.get(blackHole.uri(), Duration.ofSeconds(1), Duration.ofMillis(300));
            } catch (java.net.http.HttpTimeoutException e) {
                System.out.println("Proveedor mudo: timeout tras " + (System.nanoTime() - start) / 1_000_000
                        + " ms (sin timeout, el hilo esperaría para siempre)");
            }
        }
        Duration shared = Bulkheads.fastCallLatency(4, 4, Duration.ofMillis(500), null);
        Duration isolated = Bulkheads.fastCallLatency(4, 4, Duration.ofMillis(500),
                new Bulkheads.Bulkhead(2, Duration.ZERO));
        System.out.println("Llamada rápida con el pool tomado por el lento: " + shared.toMillis() + " ms; con bulkhead: "
                + isolated.toMillis() + " ms");
    }
}
