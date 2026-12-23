package dev.raul.oskar.learning.java.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.resilience.CircuitBreaker.State;
import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(60)
class ResilienceTest {

    /** Un reloj que avanza a mano: el paso del tiempo se prueba sin dormir. */
    static final class ManualClock extends Clock {
        private Instant now = Instant.parse("2026-12-23T12:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }

    @Nested
    class Timeouts_ {

        @Test
        void aSilentProviderIsCutByTheRequestTimeout() throws IOException {
            try (var blackHole = new Timeouts.BlackHole()) {
                long start = System.nanoTime();
                assertThatThrownBy(() -> Timeouts.get(blackHole.uri(), Duration.ofSeconds(1), Duration.ofMillis(200)))
                        .isInstanceOf(HttpTimeoutException.class);
                assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(5));
            }
        }

        @Test
        void anyCallCanHaveADeadline() {
            var slow = Timeouts.withTimeout(() -> {
                try {
                    Thread.sleep(2_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "tarde";
            }, Duration.ofMillis(100));
            assertThatThrownBy(slow::get).isInstanceOf(ExecutionException.class).hasCauseInstanceOf(TimeoutException.class);
            assertThat(Timeouts.withTimeout(() -> "a tiempo", Duration.ofSeconds(1)).join()).isEqualTo("a tiempo");
        }
    }

    @Nested
    class Retries {

        @Test
        void backoffGrowsExponentiallyUpToTheCapWithJitter() {
            var retry = new Retry(10, Duration.ofMillis(100), Duration.ofSeconds(2), e -> true, 42);
            for (int attempt = 0; attempt < 10; attempt++) {
                long ceiling = Math.min(2_000, 100L << attempt);
                assertThat(retry.backoff(attempt)).isBetween(Duration.ZERO, Duration.ofMillis(ceiling));
            }
            var same = new Retry(10, Duration.ofMillis(100), Duration.ofSeconds(2), e -> true, 42);
            var other = new Retry(10, Duration.ofMillis(100), Duration.ofSeconds(2), e -> true, 42);
            assertThat(same.backoff(5)).isEqualTo(other.backoff(5)); // con semilla: reproducible
        }

        @Test
        void retriesTransientFailuresUntilSuccess() throws Exception {
            var calls = new AtomicInteger();
            var retry = new Retry(5, Duration.ofMillis(5), Duration.ofMillis(50), e -> e instanceof IOException, 1);
            String result = retry.call(() -> {
                if (calls.incrementAndGet() < 3) {
                    throw new IOException("conexión reiniciada");
                }
                return "ok";
            });
            assertThat(result).isEqualTo("ok");
            assertThat(calls).hasValue(3);
            assertThat(retry.waits()).hasSize(2);
        }

        @Test
        void doesNotRetryWhatIsNotRetryableNorBeyondTheLimit() {
            var calls = new AtomicInteger();
            var retry = new Retry(3, Duration.ofMillis(1), Duration.ofMillis(5), e -> e instanceof IOException, 1);
            assertThatThrownBy(() -> retry.call(() -> {
                calls.incrementAndGet();
                throw new IllegalArgumentException("tarjeta rechazada"); // reintentar no la arregla
            })).isInstanceOf(IllegalArgumentException.class);
            assertThat(calls).hasValue(1);

            calls.set(0);
            assertThatThrownBy(() -> retry.call(() -> {
                calls.incrementAndGet();
                throw new IOException("caído");
            })).isInstanceOf(IOException.class);
            assertThat(calls).hasValue(3);
        }
    }

    @Nested
    class Breaker {

        @Test
        void opensAfterConsecutiveFailuresAndFailsFast() {
            var clock = new ManualClock();
            var breaker = new CircuitBreaker(3, Duration.ofSeconds(30), clock);
            var providerCalls = new AtomicInteger();
            for (int i = 0; i < 3; i++) {
                assertThatThrownBy(() -> breaker.call(() -> {
                    providerCalls.incrementAndGet();
                    throw new IOException("timeout");
                })).isInstanceOf(IOException.class);
            }
            assertThat(breaker.state()).isEqualTo(State.OPEN);
            assertThatThrownBy(() -> breaker.call(() -> providerCalls.incrementAndGet()))
                    .isInstanceOf(CircuitBreaker.OpenException.class);
            assertThat(providerCalls).hasValue(3); // abierto: el proveedor descansa
        }

        @Test
        void halfOpenLetsOneTrialThroughAndClosesOnSuccess() throws Exception {
            var clock = new ManualClock();
            var breaker = new CircuitBreaker(1, Duration.ofSeconds(30), clock);
            assertThatThrownBy(() -> breaker.call(() -> {
                throw new IOException("caído");
            })).isInstanceOf(IOException.class);
            clock.advance(Duration.ofSeconds(31));
            assertThat(breaker.state()).isEqualTo(State.HALF_OPEN);
            assertThat(breaker.call(() -> "volvió")).isEqualTo("volvió");
            assertThat(breaker.state()).isEqualTo(State.CLOSED);
        }

        @Test
        void aFailedTrialOpensItAgain() {
            var clock = new ManualClock();
            var breaker = new CircuitBreaker(2, Duration.ofSeconds(30), clock);
            for (int i = 0; i < 2; i++) {
                assertThatThrownBy(() -> breaker.call(() -> {
                    throw new IOException("caído");
                })).isInstanceOf(IOException.class);
            }
            clock.advance(Duration.ofSeconds(30));
            assertThatThrownBy(() -> breaker.call(() -> {
                throw new IOException("sigue caído");
            })).isInstanceOf(IOException.class);
            assertThat(breaker.state()).isEqualTo(State.OPEN); // un solo fallo en semiabierto basta
        }
    }

    @Nested
    class BulkheadsAndFallbacks {

        @Test
        void aSlowProviderStarvesASharedPoolButNotABulkheadedOne() throws InterruptedException {
            Duration shared = Bulkheads.fastCallLatency(4, 4, Duration.ofMillis(400), null);
            Duration isolated = Bulkheads.fastCallLatency(4, 4, Duration.ofMillis(400),
                    new Bulkheads.Bulkhead(2, Duration.ZERO));
            assertThat(shared).isGreaterThan(Duration.ofMillis(200));  // esperó a que se liberara un hilo
            assertThat(isolated).isLessThan(Duration.ofMillis(100));   // el lento solo tenía 2 de 4
        }

        @Test
        void aFullBulkheadRejectsInsteadOfQueueing() throws Exception {
            var bulkhead = new Bulkheads.Bulkhead(1, Duration.ZERO);
            var inside = new java.util.concurrent.CountDownLatch(1);
            var release = new java.util.concurrent.CountDownLatch(1);
            Thread holder = new Thread(() -> {
                try {
                    bulkhead.call(() -> {
                        inside.countDown();
                        release.await();
                        return null;
                    });
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            });
            holder.start();
            inside.await();
            assertThatThrownBy(() -> bulkhead.call(() -> "otro")).isInstanceOf(Bulkheads.RejectedException.class);
            release.countDown();
            holder.join();
            assertThat(bulkhead.call(() -> "ya hay lugar")).isEqualTo("ya hay lugar");
        }

        @Test
        void aStaleValueBeatsAnErrorWithinItsWindow() {
            var clock = new ManualClock();
            var failing = new java.util.concurrent.atomic.AtomicBoolean();
            var loads = new AtomicInteger();
            var cache = new StaleCache<String, Long>(sku -> {
                loads.incrementAndGet();
                if (failing.get()) {
                    throw new IllegalStateException("catálogo caído");
                }
                return 12_000L;
            }, Duration.ofMinutes(1), Duration.ofMinutes(10), clock);

            assertThat(cache.get("CAF-0001")).isEqualTo(12_000L);
            assertThat(cache.get("CAF-0001")).isEqualTo(12_000L);
            assertThat(loads).hasValue(1);                        // fresco: no llama
            failing.set(true);
            clock.advance(Duration.ofMinutes(5));
            assertThat(cache.get("CAF-0001")).isEqualTo(12_000L);  // falla, pero hay uno de hace 5 minutos
            clock.advance(Duration.ofMinutes(10));
            assertThatThrownBy(() -> cache.get("CAF-0001")).isInstanceOf(IllegalStateException.class); // demasiado viejo
        }
    }
}
