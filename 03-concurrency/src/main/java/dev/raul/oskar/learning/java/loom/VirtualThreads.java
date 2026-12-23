package dev.raul.oskar.learning.java.loom;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

/**
 * Hilos virtuales [21]: hilos de Java que no son hilos del sistema. Se montan sobre unos pocos hilos portadores
 * (<em>carriers</em>, un {@code ForkJoinPool} propio con tantos hilos como núcleos) y, cuando bloquean en E/S o en
 * {@code sleep}, se desmontan: su pila se guarda en el heap y el carrier queda libre para otro.
 */
public final class VirtualThreads {

    private VirtualThreads() {
    }

    /** Crear uno: con el builder, o con {@code Thread.startVirtualThread}. */
    public static String describe() throws InterruptedException {
        StringBuilder out = new StringBuilder();
        Thread vt = Thread.ofVirtual().name("pedido-42").start(() -> out.append(Thread.currentThread()));
        vt.join();
        return out.toString(); // VirtualThread[#N,pedido-42]/runnable@ForkJoinPool-1-worker-M
    }

    public static boolean isVirtual() throws InterruptedException {
        boolean[] result = new boolean[1];
        Thread vt = Thread.startVirtualThread(() -> result[0] = Thread.currentThread().isVirtual());
        vt.join();
        return result[0];
    }

    /**
     * Diez mil tareas que esperan 100 ms cada una, con un hilo virtual por tarea: tardan poco más de 100 ms en total.
     * Con un pool de 200 hilos de plataforma (los de Tomcat) serían 50 rondas: unos 5 s.
     */
    public static Duration manySleepingTasks(int tasks, Duration sleep) {
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, tasks).forEach(i -> executor.submit(() -> {
                Thread.sleep(sleep);
                return i;
            }));
        } // close() espera a que terminen todas
        return Duration.ofNanos(System.nanoTime() - start);
    }

    /** La misma carga con un pool fijo de hilos de plataforma, para comparar. */
    public static Duration manySleepingTasksOnPlatformPool(int tasks, Duration sleep, int poolSize) {
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newFixedThreadPool(poolSize)) {
            IntStream.range(0, tasks).forEach(i -> executor.submit(() -> {
                Thread.sleep(sleep);
                return i;
            }));
        }
        return Duration.ofNanos(System.nanoTime() - start);
    }

    /**
     * {@code ThreadMXBean} solo cuenta hilos de plataforma: con miles de hilos virtuales vivos, el conteo apenas se
     * mueve. Para verlos hace falta {@code jcmd <pid> Thread.dump_to_file -format=json}.
     */
    public static int[] mxBeanCountWhileVirtualThreadsAreAlive(int virtualThreads) throws InterruptedException {
        int before = ManagementFactory.getThreadMXBean().getThreadCount();
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(virtualThreads);
        Thread[] threads = new Thread[virtualThreads];
        for (int i = 0; i < virtualThreads; i++) {
            threads[i] = Thread.startVirtualThread(() -> {
                started.countDown();
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        started.await(10, TimeUnit.SECONDS);
        int during = ManagementFactory.getThreadMXBean().getThreadCount();
        release.countDown();
        for (Thread t : threads) {
            t.join();
        }
        return new int[] {before, during};
    }
}
