package dev.raul.oskar.learning.java.loom;

import java.time.Duration;

/**
 * Recorrido corto de la lección {@code loom}. Los casos completos están en {@code LoomTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== Un hilo virtual ==");
        System.out.println(VirtualThreads.describe());

        System.out.println("== 10 000 tareas de 100 ms ==");
        System.out.println("virtuales: " + VirtualThreads.manySleepingTasks(10_000, Duration.ofMillis(100)).toMillis() + " ms");
        System.out.println("pool de 200: " + VirtualThreads.manySleepingTasksOnPlatformPool(2_000, Duration.ofMillis(100), 200).toMillis()
                + " ms (solo 2 000 tareas: con 10 000 serían ~5 s)");

        System.out.println("== Pinning (Java 21) ==");
        System.out.println("synchronized + sleep: " + Pinning.sleepInsideSynchronized(200, Duration.ofMillis(20)).toMillis() + " ms");
        System.out.println("ReentrantLock + sleep: " + Pinning.sleepInsideReentrantLock(200, Duration.ofMillis(20)).toMillis() + " ms");

        System.out.println("== El límite lo pone un semáforo ==");
        System.out.println("sin límite, la pasarela ve a la vez: " + ConcurrencyLimit.unlimited(1_000, Duration.ofMillis(50)));
        System.out.println("con Semaphore(10): " + ConcurrencyLimit.limited(1_000, Duration.ofMillis(5), 10));
    }
}
