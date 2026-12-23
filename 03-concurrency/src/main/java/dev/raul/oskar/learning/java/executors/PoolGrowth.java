package dev.raul.oskar.learning.java.executors;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * El orden real en que crece un {@code ThreadPoolExecutor}, que casi nadie recuerda: primero hilos hasta
 * {@code core}, luego <b>la cola</b>, y solo con la cola llena, hilos hasta {@code max}; después, rechazo. Con una cola
 * sin límite, nunca pasa de {@code core}.
 */
public final class PoolGrowth {

    private PoolGrowth() {
    }

    /** Una foto del pool después de cada envío: hilos vivos, tareas en cola y si se rechazó. */
    public record Step(int submitted, int poolSize, int queued, boolean rejected) {
    }

    /**
     * Envía {@code tasks} tareas que se quedan bloqueadas (para que nadie termine) a un pool con {@code core},
     * {@code max} y una cola de {@code queueCapacity} (o sin límite si es negativa), y registra cada paso.
     */
    public static List<Step> trace(int core, int max, int queueCapacity, int tasks) throws InterruptedException {
        BlockingQueue<Runnable> queue = queueCapacity < 0 ? new LinkedBlockingQueue<>() : new ArrayBlockingQueue<>(queueCapacity);
        ThreadPoolExecutor pool = new ThreadPoolExecutor(core, max, 30, TimeUnit.SECONDS, queue,
                new ThreadPoolExecutor.AbortPolicy());
        CountDownLatch release = new CountDownLatch(1);
        List<Step> steps = new ArrayList<>();
        try {
            for (int i = 1; i <= tasks; i++) {
                boolean rejected = false;
                try {
                    pool.execute(() -> awaitQuietly(release));
                } catch (RejectedExecutionException e) {
                    rejected = true;
                }
                steps.add(new Step(i, pool.getPoolSize(), pool.getQueue().size(), rejected));
            }
        } finally {
            release.countDown();
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
        return steps;
    }

    /**
     * Con {@code CallerRunsPolicy}, la tarea rechazada la ejecuta el hilo que la envió: el productor se frena solo
     * (contrapresión) en lugar de perder trabajo o lanzar.
     */
    public static List<String> callerRunsThreads(int tasks) throws InterruptedException {
        List<String> threads = java.util.Collections.synchronizedList(new ArrayList<>());
        RejectedExecutionHandler callerRuns = new ThreadPoolExecutor.CallerRunsPolicy();
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1),
                Pools.namedThreadFactory("worker"), callerRuns);
        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                threads.add(Thread.currentThread().getName());
                sleepQuietly(20);
            });
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        return threads;
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
