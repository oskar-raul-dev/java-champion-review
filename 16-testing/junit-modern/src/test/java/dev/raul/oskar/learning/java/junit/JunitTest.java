package dev.raul.oskar.learning.java.junit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.condition.EnabledIf;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.converter.ConvertWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.opentest4j.AssertionFailedError;

/** El modelo de extensiones de Jupiter y lo que trajo después de JUnit 4. */
class JunitTest {

    @Nested
    @ExtendWith({TimingExtension.class, InventoryExtension.class})
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class Extensions {

        @Test
        @Order(1)
        void aParameterResolverInjectsAPreparedInventory(Inventory inventory) {
            assertThat(inventory.available("TAZ-0001")).isEqualTo(2);
        }

        @Test
        @Order(2)
        void theTimingExtensionRecordedThePreviousTest() {
            assertThat(TimingExtension.TIMINGS).anyMatch(t -> t.startsWith("aParameterResolverInjectsAPreparedInventory "));
        }
    }

    /** Registro declarativo de un resolver, y la misma instancia para dos parámetros de una prueba. */
    @Nested
    @ExtendWith(InventoryExtension.class)
    class ParameterResolution {

        @Test
        void bothParametersAreTheSameInventory(Inventory a, Inventory b) {
            assertThat(a).isSameAs(b);
            assertThat(a.reserve("CAF-0001", 4)).isTrue();
            assertThat(b.available("CAF-0001")).isEqualTo(6);
        }

        @Test
        void eachTestGetsAFreshOne(Inventory inventory) {
            assertThat(inventory.available("CAF-0001")).isEqualTo(10);
        }
    }

    /** Registro programático: la extensión es un campo, se configura con código y la prueba la puede consultar. */
    @Nested
    class ProgrammaticRegistration {

        static final AtomicInteger CALLS = new AtomicInteger();

        @RegisterExtension
        static final org.junit.jupiter.api.extension.BeforeEachCallback COUNTER = context -> CALLS.incrementAndGet();

        @Test
        void theCallbackRanBeforeThisTest() {
            assertThat(CALLS.get()).isGreaterThanOrEqualTo(1);
        }
    }

    @Nested
    class KnownBugs {

        @Test
        @KnownBugExtension.KnownBug(ticket = "TIENDA-42", failsWith = ArithmeticException.class)
        void aKnownBugIsReportedAsAbortedNotFailed() {
            Math.addExact(Long.MAX_VALUE, 1); // falla: el handler lo convierte en "abortada"
        }

    }

    @Nested
    class Parameterized {

        @ParameterizedTest(name = "{0} = {1} centavos")
        @CsvSource({"12.50 MXN, 1250", "0.05 MXN, 5", "1000 USD, 100000"})
        void anArgumentConverterParsesMoney(@ConvertWith(MoneyConverter.class) Money money, long cents) {
            assertThat(money.cents()).isEqualTo(cents);
        }

        @TestFactory
        Stream<DynamicTest> dynamicTestsFromData() {
            return Stream.of(1, 10, 50, 100)
                    .map(q -> dynamicTest(q + " unidades se reservan si hay", () ->
                            assertThat(new Inventory().put("X", 100).reserve("X", q)).isTrue()));
        }

        @RepeatedTest(value = 3, name = "intento {currentRepetition} de {totalRepetitions}")
        void repeatedTests(RepetitionInfo info) {
            assertThat(info.getCurrentRepetition()).isBetween(1, 3);
        }
    }

    @Nested
    class TimeoutsAndConditions {

        @Test
        void assertTimeoutWaitsButPreemptiveAborts() {
            // assertTimeout deja terminar el bloque y después compara; el preventivo lo corta en otro hilo
            long start = System.nanoTime();
            try {
                assertTimeout(Duration.ofMillis(50), () -> Thread.sleep(200));
            } catch (AssertionFailedError expected) {
                assertThat(Duration.ofNanos(System.nanoTime() - start)).isGreaterThanOrEqualTo(Duration.ofMillis(200));
            }
            start = System.nanoTime();
            try {
                assertTimeoutPreemptively(Duration.ofMillis(50), () -> Thread.sleep(2_000));
            } catch (AssertionFailedError expected) {
                assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(1_000));
            }
        }

        static boolean shopIsOpen() {
            return true;
        }

        @Test
        @EnabledIf("shopIsOpen")
        @Tag("rapida")
        void conditionsAndTags() {
            assertThat(List.of("rapida")).contains("rapida");
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class PerClassLifecycle {

        private int counter;

        @Test
        void first() {
            counter++;
        }

        @Test
        void second() {
            counter++;
        }

        @AfterAll
        void bothTestsSharedTheInstance() {
            assertThat(counter).isEqualTo(2); // con PER_METHOD (lo normal) cada prueba tendría su instancia
        }
    }
}
