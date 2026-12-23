package dev.raul.oskar.learning.java.resilience;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

/**
 * Reintentos con backoff exponencial y jitter. Sin espera, los reintentos martillan a un proveedor que ya está mal;
 * sin jitter, mil clientes que fallaron a la vez reintentan a la vez (manada estruendosa). Y solo se reintenta lo que
 * es seguro repetir: una lectura, o una escritura con clave de idempotencia; nunca un cobro sin ella.
 */
public final class Retry {

    private final int maxAttempts;
    private final Duration base;
    private final Duration cap;
    private final Predicate<Exception> retryable;
    private final Random random;
    private final List<Duration> waits = new ArrayList<>();

    public Retry(int maxAttempts, Duration base, Duration cap, Predicate<Exception> retryable, long seed) {
        this.maxAttempts = maxAttempts;
        this.base = base;
        this.cap = cap;
        this.retryable = retryable;
        this.random = new Random(seed); // con semilla: las esperas son reproducibles en las pruebas
    }

    /**
     * "Full jitter" (AWS): espera un tiempo al azar entre 0 y {@code min(cap, base · 2^intento)}. Reparte los
     * reintentos de muchos clientes en el tiempo en lugar de sincronizarlos.
     */
    public Duration backoff(int attempt) {
        long ceiling = Math.min(cap.toMillis(), base.toMillis() << Math.min(attempt, 30));
        return Duration.ofMillis(ceiling == 0 ? 0 : random.nextLong(ceiling + 1));
    }

    public <T> T call(Callable<T> action) throws Exception {
        for (int attempt = 0; ; attempt++) {
            try {
                return action.call();
            } catch (Exception e) {
                if (!retryable.test(e) || attempt + 1 >= maxAttempts) {
                    throw e; // no reintentable, o se acabaron los intentos
                }
                Duration wait = backoff(attempt);
                waits.add(wait);
                Thread.sleep(wait);
            }
        }
    }

    /** Las esperas que hizo, para comprobar el backoff. */
    public List<Duration> waits() {
        return List.copyOf(waits);
    }
}
