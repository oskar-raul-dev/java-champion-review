package dev.raul.oskar.learning.java.concurrency25;

import java.time.Duration;
import java.util.concurrent.Executors;

/**
 * JEP 491 [24]: un hilo virtual que se bloquea dentro de {@code synchronized} ya no fija su carrier. La misma carga
 * que en {@code loom} (200 tareas que duermen 20 ms dentro de un {@code synchronized}, cada una con su lock) tardaba
 * en 21 unas {@code 200 × 20 ms / núcleos}; en 25 tarda poco más que una sola tarea.
 */
public final class PinningGone {

    private PinningGone() {
    }

    public static Duration sleepInsideSynchronized(int tasks, Duration sleep) {
        long start = System.nanoTime();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < tasks; i++) {
                Object lock = new Object();
                executor.submit(() -> {
                    synchronized (lock) {
                        Thread.sleep(sleep);
                    }
                    return null;
                });
            }
        }
        return Duration.ofNanos(System.nanoTime() - start);
    }
}
