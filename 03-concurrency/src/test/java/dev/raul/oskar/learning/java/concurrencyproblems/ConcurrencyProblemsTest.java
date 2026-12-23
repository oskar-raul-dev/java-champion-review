package dev.raul.oskar.learning.java.concurrencyproblems;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import dev.raul.oskar.learning.java.jmm.ConcurrencyHarness;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Los problemas clásicos de la lección {@code concurrencyproblems}: cada uno con una prueba que fuerza la carrera y
 * otra que demuestra el arreglo.
 */
@Timeout(60)
class ConcurrencyProblemsTest {

    @Nested
    class CheckThenActRaces {

        @Test
        void existsThenSaveCreatesDuplicates() throws Exception {
            assumeTrue(Runtime.getRuntime().availableProcessors() > 1, "hace falta más de un núcleo");
            boolean duplicated = false;
            for (int attempt = 0; attempt < 50 && !duplicated; attempt++) {
                var registry = new CheckThenAct.BrokenRegistry();
                ConcurrencyHarness.runConcurrently(8, Duration.ofSeconds(5), () -> registry.register("ana@correo.mx"));
                duplicated = registry.size() > 1;
            }
            assertThat(duplicated).as("en 50 intentos, algún email quedó duplicado").isTrue();
        }

        @Test
        void putIfAbsentDecidesASingleWinner() throws Exception {
            var registry = new CheckThenAct.AtomicRegistry();
            AtomicInteger winners = new AtomicInteger();
            ConcurrencyHarness.runConcurrently(8, Duration.ofSeconds(5), () -> {
                if (registry.register("ana@correo.mx")) {
                    winners.incrementAndGet();
                }
            });
            assertThat(winners).hasValue(1);
            assertThat(registry.size()).isEqualTo(1);
        }
    }

    @Nested
    class Stampede {

        @Test
        void singleFlightLoadsOnceForAThousandConcurrentRequests() throws Exception {
            var cache = new SingleFlightCache<String, String>(sku -> {
                sleep(200); // la consulta lenta
                return "precio de " + sku;
            });
            ConcurrencyHarness.runConcurrently(100, Duration.ofSeconds(10), () -> {
                for (int i = 0; i < 10; i++) {
                    assertThat(cache.get("ELE-0042")).isEqualTo("precio de ELE-0042");
                }
            });
            assertThat(cache.loads()).isEqualTo(1);
        }

        @Test
        void aFailedLoadIsNotCached() {
            AtomicInteger calls = new AtomicInteger();
            var cache = new SingleFlightCache<String, String>(sku -> {
                if (calls.incrementAndGet() == 1) {
                    throw new IllegalStateException("base caída");
                }
                return "ok";
            });
            assertThatThrownBy(() -> cache.get("ELE-0042")).hasMessage("base caída");
            assertThat(cache.get("ELE-0042")).isEqualTo("ok");
        }
    }

    @Nested
    class RateLimiting {

        @Test
        void tokenBucketAllowsABurstThenTheRate() {
            var clock = new MutableClock(Instant.parse("2026-12-22T10:00:00Z"));
            var bucket = new TokenBucket(5, 10, clock); // ráfaga de 5, 10 por segundo
            int burst = 0;
            while (bucket.tryAcquire()) {
                burst++;
            }
            assertThat(burst).isEqualTo(5);
            clock.advance(Duration.ofMillis(100));      // una ficha nueva
            assertThat(bucket.tryAcquire()).isTrue();
            assertThat(bucket.tryAcquire()).isFalse();
            clock.advance(Duration.ofSeconds(10));      // se llena, pero no pasa de la capacidad
            int refill = 0;
            while (bucket.tryAcquire()) {
                refill++;
            }
            assertThat(refill).isEqualTo(5);
        }
    }

    @Nested
    class Philosophers {

        @Test
        void orderedForksAndAWaiterBothAvoidTheDeadlock() throws Exception {
            for (var strategy : DiningPhilosophers.Strategy.values()) {
                var table = new DiningPhilosophers(5, strategy);
                AtomicInteger seat = new AtomicInteger();
                ConcurrencyHarness.runConcurrently(5, Duration.ofSeconds(20), () -> {
                    int me = seat.getAndIncrement();
                    for (int i = 0; i < 2_000; i++) {
                        try {
                            table.eat(me);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                });
                for (int p = 0; p < 5; p++) {
                    assertThat(table.meals(p)).as("%s, filósofo %d", strategy, p).isEqualTo(2_000);
                }
            }
        }
    }

    @Nested
    class PublishAfterSave {

        @Test
        void publishingBeforeTheCommitAnnouncesAnOrderThatDoesNotExist() {
            var db = new Outbox.FakeDatabase();
            List<Outbox.OrderPlaced> broker = new ArrayList<>();
            db.failNextCommit();
            assertThatThrownBy(() -> Outbox.placeAndPublishInline(db, "ORD-00000042", broker::add))
                    .hasMessageContaining("commit falló");
            assertThat(db.orders).isEmpty();
            assertThat(broker).extracting(Outbox.OrderPlaced::orderId).containsExactly("ORD-00000042"); // ¡salió!
        }

        @Test
        void outboxPublishesOnlyCommittedOrders() {
            var db = new Outbox.FakeDatabase();
            List<Outbox.OrderPlaced> broker = new ArrayList<>();
            db.failNextCommit();
            assertThatThrownBy(() -> Outbox.placeWithOutbox(db, "ORD-00000042")).isInstanceOf(IllegalStateException.class);
            Outbox.placeWithOutbox(db, "ORD-00000043");
            assertThat(Outbox.relay(db, broker::add, false)).isEqualTo(1);
            assertThat(broker).extracting(Outbox.OrderPlaced::orderId).containsExactly("ORD-00000043");
        }

        @Test
        void theRelayIsAtLeastOnceSoConsumersMustBeIdempotent() {
            var db = new Outbox.FakeDatabase();
            Outbox.placeWithOutbox(db, "ORD-00000043");
            var consumer = new Outbox.IdempotentConsumer();
            Outbox.relay(db, consumer, true);   // se cae antes de marcar: el evento queda
            Outbox.relay(db, consumer, false);  // lo publica otra vez
            assertThat(consumer.effects()).containsExactly("correo de confirmación para ORD-00000043");
        }
    }

    @Nested
    class DuplicatePayments {

        @Test
        void naiveReplicasChargeTwice() throws Exception {
            assumeTrue(Runtime.getRuntime().availableProcessors() > 1, "hace falta más de un núcleo");
            boolean doubleCharged = false;
            for (int attempt = 0; attempt < 50 && !doubleCharged; attempt++) {
                var gateway = new IdempotentPayments.Gateway();
                Map<String, Boolean> paid = new ConcurrentHashMap<>();
                var replica = new IdempotentPayments.NaiveWorker(paid, gateway);
                ConcurrencyHarness.runConcurrently(4, Duration.ofSeconds(5), () -> replica.handle("KEY-1", "ORD-1"));
                doubleCharged = gateway.chargesFor("ORD-1") > 1;
            }
            assertThat(doubleCharged).as("en 50 intentos, algún pedido se cobró dos veces").isTrue();
        }

        @Test
        void claimingTheKeyChargesExactlyOnce() throws Exception {
            var gateway = new IdempotentPayments.Gateway();
            Map<String, String> claims = new ConcurrentHashMap<>();
            AtomicInteger replicaIds = new AtomicInteger();
            ConcurrencyHarness.runConcurrently(5, Duration.ofSeconds(5), () -> {
                var worker = new IdempotentPayments.ClaimingWorker(claims, gateway, "réplica-" + replicaIds.incrementAndGet());
                for (int order = 0; order < 1_000; order++) {
                    worker.handle("KEY-" + order, "ORD-" + order); // las 5 réplicas reciben los mismos 1 000 mensajes
                }
            });
            for (int order = 0; order < 1_000; order++) {
                assertThat(gateway.chargesFor("ORD-" + order)).isEqualTo(1);
            }
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Un reloj que avanza a mano, para probar lo que depende del tiempo sin dormir. */
    static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant start) {
            now = start;
        }

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
