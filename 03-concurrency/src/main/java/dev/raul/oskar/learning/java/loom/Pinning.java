package dev.raul.oskar.learning.java.loom;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * <em>Pinning</em> en Java 21: un hilo virtual que bloquea <b>dentro de un {@code synchronized}</b> (o en código
 * nativo) no se desmonta y retiene a su carrier. Con todos los carriers retenidos, los demás hilos virtuales esperan
 * aunque haya trabajo listo: el paralelismo cae al número de núcleos. Con {@code ReentrantLock} no pasa. Java 24
 * (JEP 491) arregló el caso de {@code synchronized}; se mide en {@code 26-java25} · {@code concurrency25}.
 * Para verlo en 21: {@code -Djdk.tracePinnedThreads=full} o el evento JFR {@code jdk.VirtualThreadPinned}.
 */
public final class Pinning {

    private Pinning() {
    }

    /** Cada tarea duerme dentro de un {@code synchronized} sobre su propio objeto: no hay contención, solo pinning. */
    public static Duration sleepInsideSynchronized(int tasks, Duration sleep) {
        return run(tasks, () -> {
            Object lock = new Object();
            synchronized (lock) {
                sleepQuietly(sleep);
            }
        });
    }

    /** Lo mismo con un {@code ReentrantLock}: el hilo virtual se desmonta al dormir. */
    public static Duration sleepInsideReentrantLock(int tasks, Duration sleep) {
        return run(tasks, () -> {
            ReentrantLock lock = new ReentrantLock();
            lock.lock();
            try {
                sleepQuietly(sleep);
            } finally {
                lock.unlock();
            }
        });
    }

    private static Duration run(int tasks, Runnable body) {
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, tasks).forEach(i -> executor.submit(body));
        }
        return Duration.ofNanos(System.nanoTime() - start);
    }

    private static void sleepQuietly(Duration d) {
        try {
            Thread.sleep(d);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
