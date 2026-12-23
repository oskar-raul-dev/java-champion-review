package dev.raul.oskar.learning.java.resilience;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Bulkhead (mamparo): compartimentos estancos para que un proveedor lento no se lleve todos los hilos. Sin él, las
 * llamadas al proveedor lento ocupan el pool entero y las llamadas rápidas (a otro proveedor sano) esperan en la cola:
 * la caída se contagia. Con un semáforo por proveedor, el lento solo puede ocupar su cupo; lo que no cabe se rechaza.
 */
public final class Bulkheads {

    /** Un compartimento: como mucho {@code permits} llamadas a la vez; las que no consiguen lugar se rechazan. */
    public static final class Bulkhead {
        private final Semaphore permits;
        private final Duration maxWait;

        public Bulkhead(int permits, Duration maxWait) {
            this.permits = new Semaphore(permits);
            this.maxWait = maxWait;
        }

        public <T> T call(Callable<T> action) throws Exception {
            if (!permits.tryAcquire(maxWait.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new RejectedException();
            }
            try {
                return action.call();
            } finally {
                permits.release();
            }
        }
    }

    public static final class RejectedException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        RejectedException() {
            super("bulkhead lleno: llamada rechazada");
        }
    }

    private Bulkheads() {
    }

    /**
     * Un pool de {@code poolSize} hilos recibe primero {@code slowCalls} llamadas lentas y luego una rápida. Devuelve
     * cuánto tardó la rápida (o el plazo si nunca terminó). Con {@code slowLimit} se limita cuántas lentas entran.
     */
    public static Duration fastCallLatency(int poolSize, int slowCalls, Duration slowLatency, Bulkhead slowLimit)
            throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        try {
            List<Future<?>> slow = new ArrayList<>();
            for (int i = 0; i < slowCalls; i++) {
                slow.add(pool.submit(() -> {
                    Callable<Void> call = () -> {
                        Thread.sleep(slowLatency);
                        return null;
                    };
                    return slowLimit == null ? call.call() : slowLimit.call(call);
                }));
            }
            Thread.sleep(50); // las lentas ya tomaron sus hilos
            long start = System.nanoTime();
            Future<String> fast = pool.submit(() -> "precio listo");
            try {
                fast.get(slowLatency.toMillis() * 2, TimeUnit.MILLISECONDS);
            } catch (TimeoutException | java.util.concurrent.ExecutionException e) {
                return slowLatency.multipliedBy(2);
            }
            return Duration.ofNanos(System.nanoTime() - start);
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
