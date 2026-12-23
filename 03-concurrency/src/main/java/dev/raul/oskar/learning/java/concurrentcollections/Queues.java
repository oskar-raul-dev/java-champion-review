package dev.raul.oskar.learning.java.concurrentcollections;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * El catálogo de colas y mapas concurrentes, cada uno con el problema que resuelve en la Tienda.
 */
public final class Queues {

    private Queues() {
    }

    /**
     * Cola acotada = contrapresión: con {@code offer} el productor se entera de que la cola está llena (y decide:
     * descartar, reintentar, avisar); con {@code put} se bloquea hasta que haya lugar. Una cola sin límite
     * ({@code LinkedBlockingQueue()}) esconde el problema hasta el {@code OutOfMemoryError}.
     */
    public static List<Boolean> offerToBoundedQueue(int capacity, int items) {
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(capacity);
        List<Boolean> accepted = new ArrayList<>();
        for (int i = 0; i < items; i++) {
            accepted.add(queue.offer("pedido-" + i));
        }
        return accepted;
    }

    /** {@link SynchronousQueue}: capacidad cero; cada entrega espera a que alguien la reciba (handoff directo). */
    public static boolean handoffWithoutConsumer(Duration wait) throws InterruptedException {
        SynchronousQueue<String> handoff = new SynchronousQueue<>();
        return handoff.offer("pedido", wait.toMillis(), TimeUnit.MILLISECONDS); // false: nadie lo tomó
    }

    /** Prioridad: los pedidos urgentes salen antes, sin importar el orden de llegada. */
    public record Job(String id, int priority) implements Comparable<Job> {
        @Override
        public int compareTo(Job o) {
            return Integer.compare(o.priority, priority); // mayor prioridad primero
        }
    }

    public static List<String> drainByPriority(List<Job> jobs) {
        PriorityBlockingQueue<Job> queue = new PriorityBlockingQueue<>(jobs);
        List<String> order = new ArrayList<>();
        Job j;
        while ((j = queue.poll()) != null) {
            order.add(j.id());
        }
        return order;
    }

    /** Un reintento programado: no sale de la {@link DelayQueue} hasta que vence su espera. */
    public record Retry(String paymentId, long readyAtNanos) implements Delayed {
        public static Retry in(String paymentId, Duration delay) {
            return new Retry(paymentId, System.nanoTime() + delay.toNanos());
        }

        @Override
        public long getDelay(TimeUnit unit) {
            return unit.convert(readyAtNanos - System.nanoTime(), TimeUnit.NANOSECONDS);
        }

        @Override
        public int compareTo(Delayed o) {
            return Long.compare(getDelay(TimeUnit.NANOSECONDS), o.getDelay(TimeUnit.NANOSECONDS));
        }
    }

    public static DelayQueue<Retry> retries() {
        return new DelayQueue<>();
    }

    /** {@link ConcurrentSkipListMap}: un mapa ordenado y concurrente; aquí, pedidos por hora para consultar rangos. */
    public static ConcurrentSkipListMap<Long, String> ordersByTime() {
        return new ConcurrentSkipListMap<>();
    }
}
