package dev.raul.oskar.learning.java.locks;

import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Los sincronizadores de {@code java.util.concurrent} y sus trampas.
 */
public final class Synchronizers {

    private Synchronizers() {
    }

    /** Un {@code Semaphore} no tiene dueño: cualquiera puede hacer {@code release} sin {@code acquire}, y los permisos crecen. */
    public static int permitsAfterReleaseWithoutAcquire(int initial) {
        Semaphore semaphore = new Semaphore(initial);
        semaphore.release(); // nadie lo adquirió
        return semaphore.availablePermits();
    }

    /** Un {@code CountDownLatch} es de un solo uso: llegado a cero, se queda abierto para siempre. */
    public static boolean latchStaysOpen() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        latch.countDown();
        latch.countDown(); // no hace nada
        return latch.await(0, TimeUnit.MILLISECONDS) && latch.getCount() == 0;
    }

    /** La acción de una {@code CyclicBarrier} corre en el último hilo que llega, y la barrera se reusa en cada ronda. */
    public static List<String> barrierActionThreads(int parties, int rounds) throws InterruptedException {
        List<String> actionThreads = new CopyOnWriteArrayList<>();
        CyclicBarrier barrier = new CyclicBarrier(parties, () -> actionThreads.add(Thread.currentThread().getName()));
        Thread[] threads = new Thread[parties];
        for (int i = 0; i < parties; i++) {
            threads[i] = new Thread(() -> {
                try {
                    for (int r = 0; r < rounds; r++) {
                        barrier.await(5, TimeUnit.SECONDS);
                    }
                } catch (InterruptedException | BrokenBarrierException | TimeoutException e) {
                    Thread.currentThread().interrupt();
                }
            }, "parte-" + i);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join(10_000);
        }
        return actionThreads;
    }

    /** Si un hilo deja de esperar (plazo vencido), la barrera queda rota para todos. */
    public static boolean barrierBreaksOnTimeout() throws InterruptedException {
        CyclicBarrier barrier = new CyclicBarrier(2);
        try {
            barrier.await(50, TimeUnit.MILLISECONDS); // el otro nunca llega
        } catch (TimeoutException | BrokenBarrierException e) {
            // esperado
        }
        return barrier.isBroken();
    }
}
