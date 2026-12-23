package dev.raul.oskar.learning.java.functional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Cada trampa de la lección {@code functional}, demostrada con una prueba.
 */
class FunctionalTest {

    @Nested
    class LambdaInternals {

        @Test
        void fourKindsOfMethodReferences() {
            assertThat(Lambdas.fourMethodReferences()).containsExactly("42", "SKU-0042", "ELE", "cba");
        }

        @Test
        void lambdaClassesAreHiddenClassesSinceJava15() {
            Class<?> type = Lambdas.nonCapturing().getClass();
            assertThat(type.isHidden()).isTrue();
            assertThat(type.getName()).contains("$$Lambda");
            assertThat(type.isSynthetic()).isTrue();
        }

        @Test
        void nonCapturingLambdaIsReusedCapturingIsNot() {
            // Detalle de implementación de HotSpot, no una garantía del lenguaje.
            assertThat(Lambdas.nonCapturing()).isSameAs(Lambdas.nonCapturing());
            assertThat(Lambdas.capturing("a")).isNotSameAs(Lambdas.capturing("a"));
        }

        @Test
        void capturedMutableStateWorksButIsASmell() {
            assertThat(Lambdas.countWithCapturedArray(List.of("a", "b", "c"))).isEqualTo(3);
        }
    }

    @Nested
    class OptionalUsage {

        private final Map<String, Optionals.Customer> customers = Map.of(
                "ana@x.mx", new Optionals.Customer("ana@x.mx", "5555"),
                "luis@x.mx", new Optionals.Customer("luis@x.mx", " "));

        @Test
        void chainingWithoutIfs() {
            assertThat(Optionals.phoneOrDefault(customers, "ana@x.mx")).isEqualTo("5555");
            assertThat(Optionals.phoneOrDefault(customers, "luis@x.mx")).isEqualTo("sin teléfono");
            assertThat(Optionals.phoneOrDefault(customers, "nadie@x.mx")).isEqualTo("sin teléfono");
        }

        @Test
        void orFallsBackToAnotherOptional() {
            assertThat(Optionals.fromCacheOrDatabase(Map.of(), customers, "ana@x.mx")).isPresent();
            assertThat(Optionals.fromCacheOrDatabase(Map.of(), Map.of(), "ana@x.mx")).isEmpty();
        }

        @Test
        void optionalStreamKeepsOnlyTheFound() {
            assertThat(Optionals.found(customers, List.of("ana@x.mx", "nadie@x.mx"))).extracting(Optionals.Customer::email)
                    .containsExactly("ana@x.mx");
        }

        @Test
        void orElseEvaluatesItsArgumentEvenWhenThereIsAValue() {
            AtomicInteger calls = new AtomicInteger();
            Optionals.orElseEvaluatesEagerly(Optional.of("x"), () -> "y" + calls.incrementAndGet(), false);
            assertThat(calls).hasValue(1);
            Optionals.orElseEvaluatesEagerly(Optional.of("x"), () -> "y" + calls.incrementAndGet(), true);
            assertThat(calls).hasValue(1); // orElseGet no lo llamó
        }

        @Test
        void orElseThrowWithoutArgumentsSinceJava10() {
            assertThatThrownBy(() -> Optional.empty().orElseThrow()).isInstanceOf(java.util.NoSuchElementException.class);
            assertThat(Optional.empty().isEmpty()).isTrue(); // [11]
        }
    }

    @Nested
    class Laziness {

        @Test
        void elementsFlowVerticallyAndFindFirstShortCircuits() {
            assertThat(StreamMechanics.traceFindFirst(List.of("HOG-1", "ELE-2", "ELE-3", "ELE-4")))
                    .containsExactly("ve HOG-1", "ve ELE-2", "mapea ELE-2", "encontró ele-2"); // ELE-3 nunca se ve
        }

        @Test
        void nothingRunsWithoutATerminalOperation() {
            assertThat(StreamMechanics.withoutTerminalOperation(List.of("a", "b"))).containsExactly("tubería armada: true");
        }

        @Test
        void sortedIsABarrier() {
            assertThat(StreamMechanics.traceSorted(List.of("B", "C", "A")))
                    .containsExactly("ve B", "ve C", "ve A", "emite A");
        }

        @Test
        void sizedSourceLetsCountSkipTheElements() {
            assertThat(StreamMechanics.peekCallsDuringCount(List.of("a", "b", "c"))).isZero();
        }

        @Test
        void spliteratorCharacteristicsDependOnTheSource() {
            assertThat(StreamMechanics.characteristics(List.of(1, 2))).containsExactly(true, true, false, false);
            assertThat(StreamMechanics.characteristics(new HashSet<>(List.of(1, 2)))).containsExactly(true, false, true, false);
            assertThat(StreamMechanics.characteristics(new java.util.TreeSet<>(List.of(1, 2)))).containsExactly(true, true, true, true);
        }

        @Test
        void aStreamCanBeConsumedOnlyOnce() {
            Stream<String> stream = Stream.of("a");
            stream.count();
            assertThatThrownBy(stream::count).isInstanceOf(IllegalStateException.class)
                    .hasMessage("stream has already been operated upon or closed");
        }
    }

    @Nested
    class Collecting {

        private final List<ShopStreams.Order> orders = List.of(
                new ShopStreams.Order("ORD-1", "ana", "ELE", 129_900),
                new ShopStreams.Order("ORD-2", "luis", "HOG", 9_900),
                new ShopStreams.Order("ORD-3", "ana", "ELE", 49_900));

        @Test
        void groupingAndCounting() {
            assertThat(ShopStreams.totalByCategory(orders)).containsExactly(Map.entry("ELE", 179_800L), Map.entry("HOG", 9_900L));
            assertThat(ShopStreams.ordersPerCustomer(orders)).containsExactly(Map.entry("ana", 2L), Map.entry("luis", 1L));
        }

        @Test
        void teeingComputesTwoResultsInOnePass() {
            assertThat(ShopStreams.cheapestAndMostExpensive(orders)).isEqualTo("ORD-2..ORD-1");
            assertThat(ShopStreams.cheapestAndMostExpensive(List.of())).isEqualTo("-..-");
        }

        @Test
        void toMapWithDuplicateKeysNeedsAMergeFunction() {
            assertThatThrownBy(() -> ShopStreams.lastOrderByCustomer(orders, false))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageStartingWith("Duplicate key ana");
            assertThat(ShopStreams.lastOrderByCustomer(orders, true)).containsEntry("ana", "ORD-3");
        }

        @Test
        void takeWhileAndDropWhileCutAtTheFirstMiss() {
            assertThat(ShopStreams.takeAndDropWhile(List.of(1L, 2L, 30L, 1L), 10))
                    .containsExactly(List.of(1L, 2L), List.of(30L, 1L)); // el último 1 no se "filtra"
        }

        @Test
        void iterateWithPredicateAndMapMulti() {
            assertThat(ShopStreams.powersOfThreeBelow(100)).containsExactly(1, 3, 9, 27, 81);
            assertThat(ShopStreams.skusOfLines(List.of(List.of("A", "B"), List.of(), List.of("C")))).containsExactly("A", "B", "C");
        }

        @Test
        void streamToListIsUnmodifiable() {
            assertThatThrownBy(() -> ShopStreams.immutableList(List.of("a")).add("b"))
                    .isInstanceOf(UnsupportedOperationException.class);
            List<String> mutable = Stream.of("a").collect(Collectors.toList());
            mutable.add("b"); // hoy funciona, pero el contrato no lo promete
            assertThat(mutable).isInstanceOf(ArrayList.class);
        }
    }

    @Nested
    class Parallel {

        @Test
        void parallelStreamsUseTheCommonPoolAndTheCallingThread() {
            assertThat(ParallelStreams.commonPoolParallelism())
                    .isEqualTo(Math.max(1, Runtime.getRuntime().availableProcessors() - 1));
            assertThat(ParallelStreams.threadsUsed(100_000)).anyMatch(n -> n.startsWith("ForkJoinPool.commonPool-worker-"));
        }

        @Test
        void aStreamLaunchedInsideAnotherPoolRunsThere() throws Exception {
            assertThat(ParallelStreams.threadsInCustomPool(100_000, 2))
                    .allMatch(n -> n.startsWith("ForkJoinPool-"))
                    .noneMatch(n -> n.startsWith("ForkJoinPool.commonPool"));
        }

        @Test
        void reductionsAreSafeSideEffectsAreNot() {
            assertThat(ParallelStreams.safeSum(1_000_000)).isEqualTo(1_000_000);
            // unsafeSum suele perder actualizaciones; no se afirma un valor porque depende de la máquina.
            assertThat(ParallelStreams.unsafeSum(1_000_000)).isLessThanOrEqualTo(1_000_000);
        }
    }
}
