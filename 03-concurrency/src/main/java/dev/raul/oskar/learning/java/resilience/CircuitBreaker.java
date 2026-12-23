package dev.raul.oskar.learning.java.resilience;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Callable;

/**
 * Circuit breaker: si el proveedor falla seguido, dejar de llamarlo un rato y fallar rápido, en lugar de esperar
 * timeouts que acumulan hilos. Tres estados:
 *
 * <ul>
 *   <li><b>Cerrado</b>: las llamadas pasan; se cuentan los fallos seguidos.</li>
 *   <li><b>Abierto</b>: tras {@code failureThreshold} fallos, las llamadas fallan al instante con
 *       {@link OpenException} durante {@code openFor}.</li>
 *   <li><b>Semiabierto</b>: pasado ese tiempo, una llamada de prueba; si sale bien se cierra, si falla se vuelve a
 *       abrir.</li>
 * </ul>
 *
 * El {@link Clock} inyectado permite probar el paso del tiempo sin esperar. Resilience4j agrega ventanas deslizantes
 * por porcentaje, llamadas lentas como fallo, varias llamadas de prueba y métricas.
 */
public final class CircuitBreaker {

    public enum State { CLOSED, OPEN, HALF_OPEN }

    /** Lo que recibe el llamador cuando el circuito está abierto: falla rápido, sin tocar al proveedor. */
    public static final class OpenException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        OpenException() {
            super("circuito abierto: no se llama al proveedor");
        }
    }

    private final int failureThreshold;
    private final Duration openFor;
    private final Clock clock;
    private State state = State.CLOSED;
    private int consecutiveFailures;
    private Instant openedAt;

    public CircuitBreaker(int failureThreshold, Duration openFor, Clock clock) {
        this.failureThreshold = failureThreshold;
        this.openFor = openFor;
        this.clock = clock;
    }

    public synchronized State state() {
        if (state == State.OPEN && !clock.instant().isBefore(openedAt.plus(openFor))) {
            state = State.HALF_OPEN;
        }
        return state;
    }

    public <T> T call(Callable<T> action) throws Exception {
        synchronized (this) {
            if (state() == State.OPEN) {
                throw new OpenException();
            }
        }
        try {
            T result = action.call();
            onSuccess();
            return result;
        } catch (Exception e) {
            onFailure();
            throw e;
        }
    }

    private synchronized void onSuccess() {
        consecutiveFailures = 0;
        state = State.CLOSED;
    }

    private synchronized void onFailure() {
        consecutiveFailures++;
        if (state == State.HALF_OPEN || consecutiveFailures >= failureThreshold) {
            state = State.OPEN;
            openedAt = clock.instant();
        }
    }
}
