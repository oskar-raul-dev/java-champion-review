package dev.raul.oskar.learning.java.jmm;

import java.time.Duration;

/**
 * Recorrido corto de la lección {@code jmm}. Los casos completos están en {@code JmmTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== El contador compartido: 8 hilos × 100 000 incrementos ==");
        for (Counters.Counter counter : new Counters.Counter[] {new Counters.PlainCounter(), new Counters.VolatileCounter(),
                new Counters.SynchronizedCounter(), new Counters.AtomicCounter(), new Counters.AdderCounter()}) {
            ConcurrencyHarness.runConcurrently(8, Duration.ofSeconds(30), () -> {
                for (int i = 0; i < 100_000; i++) {
                    counter.increment();
                }
            });
            System.out.printf("  %-20s %,d%n", counter.getClass().getSimpleName(), counter.get());
        }

        System.out.println("== happens-before ==");
        System.out.println("start/join: " + HappensBefore.startAndJoin(21));
        System.out.println("volatile publica: " + HappensBefore.volatilePublishes());

        System.out.println("== Fuga de this ==");
        var registry = new SafePublication.EventRegistry();
        new SafePublication.Listener(registry, "pagos");
        System.out.println("el registro vio: " + registry.seen());
    }
}
