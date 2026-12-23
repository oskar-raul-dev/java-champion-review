package dev.raul.oskar.learning.java.jmm;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Herramientas para probar código concurrente (también las usa la lección {@code locks}): un pistoletazo de salida
 * con {@code CountDownLatch} para que todos los hilos arranquen a la vez, un plazo en todo, y un vigilante de
 * deadlocks con {@code ThreadMXBean}.
 */
public final class ConcurrencyHarness {

    private ConcurrencyHarness() {
    }

    /**
     * Corre {@code task} en {@code threads} hilos que arrancan juntos, y espera a que terminen todos dentro del plazo.
     * Si alguno lanza, se relanza la primera excepción con las demás como suprimidas.
     */
    public static void runConcurrently(int threads, Duration timeout, Runnable task) throws InterruptedException, TimeoutException {
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        List<Throwable> failures = java.util.Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    task.run();
                } catch (Throwable e) {
                    failures.add(e);
                } finally {
                    done.countDown();
                }
            }, "harness-" + i);
            t.setDaemon(true); // si algo se cuelga, no impide que la JVM de pruebas termine
            t.start();
        }
        ready.await();
        start.countDown(); // ¡fuera!
        if (!done.await(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
            throw new TimeoutException("los hilos no terminaron en " + timeout);
        }
        if (!failures.isEmpty()) {
            RuntimeException first = new RuntimeException("falló un hilo", failures.get(0));
            failures.stream().skip(1).forEach(first::addSuppressed);
            throw first;
        }
    }

    /** Los nombres de los hilos en deadlock (monitores o locks de {@code java.util.concurrent}), si hay. */
    public static List<String> deadlockedThreads() {
        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long[] ids = mx.findDeadlockedThreads();
        if (ids == null) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        for (ThreadInfo info : mx.getThreadInfo(ids)) {
            if (info != null) {
                names.add(info.getThreadName());
            }
        }
        return names;
    }
}
