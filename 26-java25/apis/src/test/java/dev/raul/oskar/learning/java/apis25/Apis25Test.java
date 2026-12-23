package dev.raul.oskar.learning.java.apis25;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(60)
@SuppressWarnings("preview")
class Apis25Test {

    @Nested
    class StreamGatherers {

        @Test
        void fixedWindowsMakeBatches() {
            assertThat(GatherersDemo.batches(List.of("O1", "O2", "O3", "O4", "O5"), 3))
                    .containsExactly(List.of("O1", "O2", "O3"), List.of("O4", "O5")); // el último, incompleto
        }

        @Test
        void slidingWindowsAndScan() {
            assertThat(GatherersDemo.movingAverage(List.of(3, 6, 9, 12), 3)).containsExactly(6.0, 9.0);
            assertThat(GatherersDemo.runningTotal(List.of(5, 3, 8))).containsExactly(5L, 8L, 16L);
        }

        @Test
        void mapConcurrentKeepsOrderAndRunsInParallel() {
            List<String> skus = IntStream.range(0, 20).mapToObj(i -> "SKU-" + i).toList();
            long start = System.nanoTime();
            List<String> results = GatherersDemo.fetchAll(skus, 10, Duration.ofMillis(100));
            Duration took = Duration.ofNanos(System.nanoTime() - start);
            assertThat(results).containsExactlyElementsOf(skus.stream().map(s -> s + ":ok").toList());
            assertThat(took).isLessThan(Duration.ofMillis(1_000)); // 20 × 100 ms en serie serían 2 s
        }

        @Test
        void aCustomGathererWithState() {
            assertThat(GatherersDemo.uniqEvents(Stream.of("PAGO", "PAGO", "ENVÍO", "ENVÍO", "PAGO")))
                    .containsExactly("PAGO", "ENVÍO", "PAGO");
        }

        @Test
        void aGathererCanShortCircuitAnInfiniteStream() {
            List<Integer> firstThree = Stream.iterate(1, i -> i / 2 + 1) // 1, 1, 1, ... deduplicado: un solo 1
                    .gather(GatherersDemo.dedupConsecutiveBy(x -> x))
                    .limit(1)
                    .toList();
            assertThat(firstThree).containsExactly(1);
        }
    }

    @Nested
    class ClassFileApi {

        @Test
        void generateLoadAndCallAClass() throws Exception {
            assertThat(ClassFiles.callGenerated(12_000)).isEqualTo(12_000);
        }

        @Test
        void readTheMethodsOfAClass() throws IOException {
            byte[] own;
            try (InputStream in = GatherersDemo.class.getResourceAsStream("GatherersDemo.class")) {
                own = in.readAllBytes();
            }
            assertThat(ClassFiles.methodsOf(own)).contains(
                    "batches (Ljava/util/List;I)Ljava/util/List;",
                    "runningTotal (Ljava/util/List;)Ljava/util/List;");
            assertThat(ClassFiles.methodsOf(ClassFiles.generatePriceTable(1))).containsExactly("price (Ljava/lang/String;)J");
        }
    }

    @Nested
    class StableValues {

        @Test
        void theValueIsComputedOnceNoMatterHowManyThreadsAsk() throws Exception {
            try (var pool = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
                var futures = IntStream.range(0, 100).mapToObj(i -> pool.submit(Stable::catalog)).toList();
                for (var f : futures) {
                    assertThat(f.get()).isEqualTo("catálogo con 200 productos");
                }
            }
            assertThat(Stable.LOADS.get()).isEqualTo(1);
        }
    }

    @Nested
    class Cryptography {

        @Test
        void hkdfDerivesTheSameKeyFromTheSameInputs() throws Exception {
            byte[] secret = "secreto compartido".getBytes(StandardCharsets.UTF_8);
            byte[] salt = "sal".getBytes(StandardCharsets.UTF_8);
            var a = Crypto25.deriveAesKey(secret, salt, "pagos".getBytes(StandardCharsets.UTF_8));
            var b = Crypto25.deriveAesKey(secret, salt, "pagos".getBytes(StandardCharsets.UTF_8));
            var other = Crypto25.deriveAesKey(secret, salt, "envíos".getBytes(StandardCharsets.UTF_8));
            assertThat(a.getEncoded()).hasSize(32).isEqualTo(b.getEncoded());
            assertThat(a.getEncoded()).isNotEqualTo(other.getEncoded()); // otro contexto, otra clave
        }

        @Test
        void postQuantumKeyEncapsulationAndSignatures() throws Exception {
            assertThat(Crypto25.kemRoundTrip()).isTrue();
            boolean[] verified = Crypto25.signAndVerify("pedido ORD-1 por 12000".getBytes(StandardCharsets.UTF_8));
            assertThat(verified[0]).isTrue();   // la firma verifica
            assertThat(verified[1]).isFalse();  // el mensaje alterado no
        }

        @Test
        void pemEncodesAPublicKey() throws Exception {
            assertThat(Crypto25.publicKeyPem()).startsWith("-----BEGIN PUBLIC KEY-----").contains("-----END PUBLIC KEY-----");
        }
    }
}
