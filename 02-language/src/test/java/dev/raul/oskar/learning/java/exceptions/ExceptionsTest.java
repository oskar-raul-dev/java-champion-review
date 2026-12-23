package dev.raul.oskar.learning.java.exceptions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.io.FileNotFoundException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.sql.SQLTransientConnectionException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Cada trampa de la lección {@code exceptions}, demostrada con una prueba.
 */
class ExceptionsTest {

    @Nested
    class TryWithResources {

        private final List<String> log = new ArrayList<>();

        @Test
        void resourcesCloseInReverseOrder() {
            Resources.twoResources(log, false, false);
            assertThat(log).containsExactly("open a", "open b", "work a", "work b", "close b", "close a");
        }

        @Test
        void closeFailuresAreSuppressedNotLost() {
            Throwable thrown = catchThrowable(() -> Resources.twoResources(log, true, true));
            assertThat(thrown).hasMessage("falla al trabajar con a");
            assertThat(thrown.getSuppressed()).extracting(Throwable::getMessage)
                    .containsExactly("falla al cerrar b", "falla al cerrar a");
            assertThat(log).containsSubsequence("close b", "close a"); // los dos se cierran aunque fallen
        }

        @Test
        void tryFinallyLosesTheOriginalException() {
            Throwable thrown = catchThrowable(() -> Resources.tryFinally(log, true, true));
            assertThat(thrown).hasMessage("falla al cerrar a"); // la del trabajo desapareció
            assertThat(thrown.getSuppressed()).isEmpty();
        }

        @Test
        void effectivelyFinalResourceSinceJava9() {
            Resources.effectivelyFinal(log);
            assertThat(log).containsExactly("open r", "work r", "close r");
        }

        @Test
        void aFailingConstructorStillClosesTheResourcesAlreadyOpened() {
            assertThatThrownBy(() -> Resources.secondConstructorFails(log)).hasMessage("no se pudo abrir b");
            assertThat(log).containsExactly("open a", "open b falla", "close a");
        }
    }

    @Nested
    class Finally {

        @Test
        void returnInFinallySwallowsTheException() {
            assertThat(FinallyTraps.returnInFinallySwallows()).isEqualTo("finally");
        }

        @Test
        void returnValueIsEvaluatedBeforeFinally() {
            assertThat(FinallyTraps.returnValueIsEvaluatedFirst()).isEqualTo(1);
        }

        @Test
        void butTheReturnedObjectCanStillChange() {
            assertThat(FinallyTraps.mutableResultChangesInFinally(new ArrayList<>())).containsExactly("try", "finally");
        }

        @Test
        void anExceptionInFinallyReplacesTheOriginal() {
            Throwable thrown = catchThrowable(FinallyTraps::exceptionInFinallyReplaces);
            assertThat(thrown).isInstanceOf(IllegalArgumentException.class).hasMessage("del finally");
            assertThat(thrown.getSuppressed()).isEmpty(); // a diferencia de try-with-resources
        }
    }

    @Nested
    class CatchingAndRethrowing {

        @Test
        void multiCatchHandlesUnrelatedTypes() {
            assertThat(Rethrow.multiCatch("io:x")).isEqualTo("FileNotFoundException");
            assertThat(Rethrow.multiCatch("uri:x")).isEqualTo("URISyntaxException");
            assertThat(Rethrow.multiCatch("ok")).isEqualTo("ok");
        }

        @Test
        void preciseRethrowKeepsTheRealType() {
            assertThatThrownBy(() -> Rethrow.preciseRethrow("io:x")).isInstanceOf(FileNotFoundException.class);
            assertThatThrownBy(() -> Rethrow.preciseRethrow("uri:x")).isInstanceOf(URISyntaxException.class);
        }

        @Test
        void lambdasMustWrapCheckedExceptions() {
            assertThatThrownBy(() -> Rethrow.unchecked().apply("io:x"))
                    .isInstanceOf(UncheckedIOException.class)
                    .hasCauseInstanceOf(FileNotFoundException.class);
            assertThatThrownBy(() -> Rethrow.unchecked().apply("uri:x")).hasCauseInstanceOf(URISyntaxException.class);
        }
    }

    @Nested
    class DomainErrors {

        @Test
        void businessErrorCarriesTheDataOfTheFailure() {
            var service = new ShopErrors.InventoryService(ShopErrors.repository(Map.of("ELE-0042", 2), false));
            assertThatThrownBy(() -> service.reserve("ELE-0042", 5))
                    .isInstanceOf(ShopErrors.OutOfStockException.class)
                    .hasMessage("sin stock de ELE-0042: pedidas 5, disponibles 2")
                    .extracting(e -> ((ShopErrors.ShopException) e).code()).isEqualTo("OUT_OF_STOCK");
        }

        @Test
        void technicalErrorIsTranslatedKeepingTheCause() {
            var service = new ShopErrors.InventoryService(ShopErrors.repository(Map.of(), true));
            Throwable thrown = catchThrowable(() -> service.reserve("ELE-0042", 1));
            assertThat(thrown)
                    .isInstanceOf(ShopErrors.InventoryUnavailableException.class)
                    .hasCauseInstanceOf(SQLTransientConnectionException.class);
            assertThat(ShopErrors.rootCause(thrown)).hasMessage("connection refused");
            // La pila conserva las dos: "Caused by: java.sql.SQLTransientConnectionException…"
        }

        @Test
        void enoughStockDoesNotThrow() {
            var service = new ShopErrors.InventoryService(ShopErrors.repository(Map.of("ELE-0042", 2), false));
            service.reserve("ELE-0042", 2);
        }
    }

    @Nested
    class CostAndMessages {

        @Test
        void stackTraceGrowsWithTheDepth() {
            assertThat(CheapExceptions.stackDepth(200)).isGreaterThan(CheapExceptions.stackDepth(0) + 150);
        }

        @Test
        void exceptionWithoutStackTraceCapturesNothing() {
            assertThat(CheapExceptions.cheapStackDepth(200)).isZero();
            var rejected = new CheapExceptions.Rejected("x");
            rejected.addSuppressed(new IllegalStateException());
            assertThat(rejected.getSuppressed()).isEmpty(); // supresión desactivada
        }

        @Test
        void helpfulNullPointerNamesTheNullLink() {
            assertThatThrownBy(() -> HelpfulNpe.emailLength(new HelpfulNpe.Order(new HelpfulNpe.Customer(null))))
                    .hasMessage("Cannot invoke \"String.length()\" because the return value of "
                            + "\"dev.raul.oskar.learning.java.exceptions.HelpfulNpe$Customer.email()\" is null");
            assertThatThrownBy(() -> HelpfulNpe.emailLength(new HelpfulNpe.Order(null)))
                    .hasMessageContaining("because the return value of")
                    .hasMessageContaining("HelpfulNpe$Order.customer()\" is null");
        }

        @Test
        void helpfulNullPointerNamesLocalsWhenCompiledWithDebugInfo() {
            assertThatThrownBy(() -> HelpfulNpe.unbox(null))
                    .hasMessage("Cannot invoke \"java.lang.Integer.intValue()\" because \"quantity\" is null");
        }
    }
}
