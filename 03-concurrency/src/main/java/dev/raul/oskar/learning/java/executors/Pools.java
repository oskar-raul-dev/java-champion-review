package dev.raul.oskar.learning.java.executors;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * El ciclo de vida de un pool y las formas de perder una excepción: nombres de hilo, apagado ordenado,
 * {@code submit} frente a {@code execute}, la inanición por subtareas en el mismo pool y la tarea programada que
 * muere en silencio.
 */
public final class Pools {

    private Pools() {
    }

    /** Hilos con nombre: en un thread dump, {@code pagos-3} dice mucho más que {@code pool-7-thread-3}. */
    public static ThreadFactory namedThreadFactory(String prefix) {
        AtomicInteger counter = new AtomicInteger();
        return runnable -> {
            Thread t = new Thread(runnable, prefix + "-" + counter.incrementAndGet());
            t.setUncaughtExceptionHandler((thread, e) -> System.err.println(thread.getName() + " murió: " + e));
            return t;
        };
    }

    /** {@code ExecutorService} es {@code AutoCloseable} desde Java 19: {@code close()} hace shutdown y espera. */
    public static List<Integer> squaresWithTryWithResources(List<Integer> numbers) throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(4, namedThreadFactory("cuadrados"))) {
            List<Callable<Integer>> tasks = numbers.stream().<Callable<Integer>>map(n -> () -> n * n).toList();
            List<Integer> results = new java.util.ArrayList<>();
            for (Future<Integer> f : pool.invokeAll(tasks)) {
                results.add(f.get());
            }
            return results;
        }
    }

    /** {@code submit} guarda la excepción dentro del {@code Future}: si nadie llama a {@code get()}, se pierde. */
    public static String submitHidesTheException() throws InterruptedException {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<?> future = pool.submit(() -> {
                throw new IllegalStateException("falló el cobro");
            });
            try {
                future.get();
                return "sin error";
            } catch (ExecutionException e) {
                return "en el get(): " + e.getCause().getMessage(); // la causa es la original
            }
        } finally {
            pool.shutdown();
        }
    }

    /**
     * Inanición: una tarea de un pool de un hilo envía una subtarea <b>al mismo pool</b> y espera su resultado. La
     * subtarea nunca corre (el único hilo está esperando). No es un deadlock de locks:
     * {@code findDeadlockedThreads} no lo ve.
     */
    public static boolean starvesWithSubtasksInTheSamePool(Duration timeout) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1, namedThreadFactory("hambre"));
        try {
            Future<String> parent = pool.submit(() -> {
                Future<String> child = pool.submit(() -> "hija");
                return child.get(); // espera algo que necesita el hilo que él mismo ocupa
            });
            try {
                parent.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
                return false;
            } catch (TimeoutException e) {
                return true;
            }
        } finally {
            pool.shutdownNow(); // interrumpe a la tarea que espera
        }
    }

    /** Una excepción en una tarea periódica cancela todas sus ejecuciones futuras, sin avisar a nadie. */
    public static int periodicRunsBeforeSilentDeath() throws Exception {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        AtomicInteger runs = new AtomicInteger();
        try {
            ScheduledFuture<?> job = scheduler.scheduleAtFixedRate(() -> {
                if (runs.incrementAndGet() == 3) {
                    throw new IllegalStateException("el reporte falló");
                }
            }, 0, 10, TimeUnit.MILLISECONDS);
            Thread.sleep(200);
            return job.isDone() ? runs.get() : -1; // isDone: ya no volverá a correr
        } finally {
            scheduler.shutdownNow();
        }
    }

    /** Apagado ordenado: {@code shutdown}, esperar, y si no alcanza, {@code shutdownNow} (que interrumpe). */
    public static List<Runnable> shutdownGracefully(ExecutorService pool, Duration grace) throws InterruptedException {
        pool.shutdown(); // no acepta más tareas; las encoladas siguen
        if (pool.awaitTermination(grace.toMillis(), TimeUnit.MILLISECONDS)) {
            return List.of();
        }
        return pool.shutdownNow(); // interrumpe las que corren y devuelve las que no empezaron
    }
}
