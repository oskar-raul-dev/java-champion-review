package dev.raul.oskar.learning.java.victims;

import java.util.concurrent.Executors;

/**
 * Víctima "pinning de hilos virtuales" (Java 21): hilos virtuales que duermen dentro de un {@code synchronized} no
 * pueden desmontarse y fijan su carrier. Con {@code -Djdk.tracePinnedThreads=full} la JVM imprime la pila del hilo
 * fijado, con {@code <== monitors:1} en el marco que tiene el monitor. JFR lo graba como
 * {@code jdk.VirtualThreadPinned}. En Java 24+ ya no pasa (JEP 491).
 */
public final class PinnedVirtualThreads {

    private PinnedVirtualThreads() {
    }

    public static void main(String[] args) {
        Victim.ready("pinned");
        long start = System.nanoTime();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) {
                Object lock = new Object(); // un lock por tarea: no hay contención, solo pinning
                executor.submit(() -> {
                    synchronized (lock) {
                        Thread.sleep(20);
                    }
                    return null;
                });
            }
        }
        System.out.println("100 tareas de 20 ms en " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
