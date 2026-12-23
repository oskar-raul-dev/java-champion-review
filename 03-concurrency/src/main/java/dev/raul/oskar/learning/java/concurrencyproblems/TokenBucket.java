package dev.raul.oskar.learning.java.concurrencyproblems;

import java.time.Clock;
import java.time.Duration;

/**
 * Limitador de tasa <em>token bucket</em>: un balde de {@code capacity} fichas que se rellena a {@code ratePerSecond};
 * cada petición gasta una. Permite ráfagas hasta la capacidad y una tasa media fija. El {@code Clock} inyectado lo
 * hace probable sin esperar de verdad.
 */
public final class TokenBucket {

    private final long capacity;
    private final double tokensPerNano;
    private final Clock clock;
    private double tokens;
    private long lastRefillNanos;

    public TokenBucket(long capacity, long ratePerSecond, Clock clock) {
        this.capacity = capacity;
        this.tokensPerNano = ratePerSecond / (double) Duration.ofSeconds(1).toNanos();
        this.clock = clock;
        this.tokens = capacity;
        this.lastRefillNanos = nanos();
    }

    public synchronized boolean tryAcquire() {
        refill();
        if (tokens >= 1) {
            tokens -= 1;
            return true;
        }
        return false;
    }

    private void refill() {
        long now = nanos();
        tokens = Math.min(capacity, tokens + (now - lastRefillNanos) * tokensPerNano);
        lastRefillNanos = now;
    }

    private long nanos() {
        var instant = clock.instant();
        return instant.getEpochSecond() * 1_000_000_000L + instant.getNano();
    }
}
