package dev.raul.oskar.learning.java.executors;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Recorrido corto de la lección {@code executors}. Los casos completos están en {@code ExecutorsTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== core 2, max 4, cola de 2: cómo crece ==");
        for (PoolGrowth.Step step : PoolGrowth.trace(2, 4, 2, 7)) {
            System.out.println("  " + step);
        }
        System.out.println("== cola sin límite: nunca pasa de core ==");
        System.out.println("  " + PoolGrowth.trace(2, 4, -1, 7).getLast());

        System.out.println("== Excepciones ==");
        System.out.println("submit: " + Pools.submitHidesTheException());
        System.out.println("tarea periódica: corrió " + Pools.periodicRunsBeforeSilentDeath() + " veces y murió");

        System.out.println("== CompletableFuture ==");
        System.out.println("sin executor: " + Futures.defaultExecutorThread());
        try (ExecutorService io = Executors.newFixedThreadPool(20, Pools.namedThreadFactory("io"))) {
            long start = System.nanoTime();
            var prices = Futures.pricesInParallel(List.of("ELE-1", "ELE-2", "HOG-3", "JUG-4", "ROP-5"), 100, io);
            System.out.printf("5 precios de 100 ms en %d ms: %s%n", (System.nanoTime() - start) / 1_000_000, prices.keySet());
        }

        System.out.println("== Dimensionar ==");
        System.out.println("E/S con 80 ms de espera y 20 de cálculo, 8 núcleos, la base aguanta 30: "
                + Sizing.ioBoundPoolSize(8, 80, 20, 30));
    }
}
