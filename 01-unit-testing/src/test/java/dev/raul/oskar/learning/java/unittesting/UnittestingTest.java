package dev.raul.oskar.learning.java.unittesting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Currency;
import java.util.List;
import java.util.stream.Stream;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * La lección es esta clase: cada {@code @Nested} muestra una herramienta de JUnit 6 o de AssertJ sobre el carrito.
 * Los nombres de los métodos dicen el comportamiento ({@code addingTheSameSkuAccumulatesTheQuantity}), no el método
 * probado ({@code testAdd}).
 */
@DisplayName("Pruebas unitarias desde el primer día")
class UnittestingTest {

    private static final Money COFFEE = Money.mxn(12_000);
    private static final Money MUG = Money.mxn(8_500);

    private Cart cart;

    /** Un carrito nuevo para cada prueba: ninguna depende del orden ni de lo que dejó otra. */
    @BeforeEach
    void newCart() {
        cart = new Cart();
    }

    @Nested
    @DisplayName("Anatomía: arrange, act, assert")
    class Anatomy {

        @Test
        @DisplayName("agregar el mismo SKU acumula la cantidad")
        void addingTheSameSkuAccumulatesTheQuantity() {
            // arrange
            cart.add("CAF-0001", 2, COFFEE);
            // act
            cart.add("CAF-0001", 3, COFFEE);
            // assert
            assertEquals(1, cart.lines().size());
            assertEquals(5, cart.units()); // primero el esperado, luego el obtenido: el orden importa en el mensaje
        }

        @Test
        void aNonPositiveQuantityIsRejected() {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> cart.add("CAF-0001", 0, COFFEE));
            assertTrue(e.getMessage().contains("positiva"));
            assertEquals(0, cart.units()); // y el carrito no cambió
        }

        @Test
        void assertAllReportsEveryFailureNotJustTheFirst() {
            cart.add("CAF-0001", 2, COFFEE);
            cart.add("TAZ-0001", 1, MUG);
            assertAll("carrito",
                    () -> assertEquals(2, cart.lines().size()),
                    () -> assertEquals(3, cart.units()),
                    () -> assertEquals(Money.mxn(32_500), cart.total()));
        }

        @Test
        void removingReturnsWhetherSomethingWasRemoved() {
            cart.add("CAF-0001", 1, COFFEE);
            assertTrue(cart.remove("CAF-0001"));
            assertEquals(List.of(), cart.lines());
            assertEquals(false, cart.remove("CAF-0001"));
        }
    }

    @Nested
    class AssertJ {

        @Test
        void fluentAssertionsReadLikeASentence() {
            cart.add("CAF-0001", 2, COFFEE);
            cart.add("TAZ-0001", 1, MUG);
            assertThat(cart.lines()).hasSize(2)
                    .extracting(Cart.Line::sku, Cart.Line::quantity)
                    .containsExactly(tuple("CAF-0001", 2), tuple("TAZ-0001", 1));
            assertThat(cart.line("TAZ-0001")).get().extracting(Cart.Line::unitPrice).isEqualTo(MUG);
            assertThat(cart.line("NO-EXISTE")).isEmpty();
        }

        @Test
        void exceptionsWithTypeAndMessage() {
            assertThatThrownBy(() -> Money.mxn(100).plus(new Money(100, Currency.getInstance("USD"))))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("monedas distintas");
            assertThatIllegalArgumentException().isThrownBy(() -> Discounts.bulkPercent(-1));
            assertThatThrownBy(() -> Money.mxn(Long.MAX_VALUE).times(2)).isInstanceOf(ArithmeticException.class);
        }

        @Test
        void assertJsFailureMessagesSayWhatIsMissing() {
            List<String> skus = List.of("CAF-0001", "TAZ-0001");
            AssertionError assertj = (AssertionError) catchThrowable(
                    () -> assertThat(skus).containsExactly("CAF-0001", "TAZ-0002"));
            AssertionError junit = (AssertionError) catchThrowable(
                    () -> assertTrue(skus.equals(List.of("CAF-0001", "TAZ-0002"))));
            assertThat(assertj.getMessage()).contains("some elements were not found:\n  [\"TAZ-0002\"]")
                    .contains("others were not expected:\n  [\"TAZ-0001\"]");
            assertThat(junit.getMessage()).isEqualTo("expected: <true> but was: <false>"); // ¿qué faltó? no lo dice
        }

        @Test
        void softAssertionsCollectEveryFailure() {
            cart.add("CAF-0001", 12, COFFEE);
            SoftAssertions soft = new SoftAssertions();
            soft.assertThat(cart.units()).isEqualTo(12);
            soft.assertThat(cart.total()).isEqualTo(Money.mxn(136_800)); // 1,440 con 5 %
            soft.assertThat(cart.total().format()).isEqualTo("$1,368.00 MXN");
            soft.assertAll(); // si fallan varias, las reporta todas juntas
        }
    }

    @Nested
    class Parameterized {

        @ParameterizedTest(name = "{0} unidades → {1} %")
        @CsvSource({
                "1,   0",
                "9,   0",   // último sin descuento
                "10,  5",   // primer borde
                "49,  5",
                "50,  10",
                "99,  10",
                "100, 15",
                "5000, 15",
        })
        void bulkDiscountAtEveryBorder(int quantity, int expectedPercent) {
            assertThat(Discounts.bulkPercent(quantity)).isEqualTo(expectedPercent);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        void invalidQuantities(int quantity) {
            assertThatIllegalArgumentException().isThrownBy(() -> Discounts.bulkPercent(quantity));
        }

        static Stream<Arguments> formats() {
            return Stream.of(
                    Arguments.of(Money.mxn(0), "$0.00 MXN"),
                    Arguments.of(Money.mxn(5), "$0.05 MXN"),
                    Arguments.of(Money.mxn(123_450), "$1,234.50 MXN"),
                    Arguments.of(Money.mxn(100_000_000), "$1,000,000.00 MXN"));
        }

        @ParameterizedTest(name = "{1}")
        @MethodSource("formats")
        void moneyFormatting(Money money, String expected) {
            assertThat(money.format()).isEqualTo(expected);
        }
    }

    @Nested
    class TheExerciseCycle {

        @Test
        void aStubFailsOnPurposeUntilYouSolveIt() {
            // rojo: así está cada ejercicio al empezar; la prueba de verdad (shippingCents(3) == …) fallaría aquí
            assertThatThrownBy(() -> ExerciseStub.shippingCents(3))
                    .isInstanceOf(UnsupportedOperationException.class)
                    .hasMessage("ejercicio 00");
        }

        @Test
        void tddStartsWithTheSimplestFailingCase() {
            // Paso 1 de TDD sobre el total: carrito vacío → 0. Paso 2: una línea. Paso 3: el descuento por volumen.
            assertThat(cart.total().isZero()).isTrue();
            cart.add("CAF-0001", 1, COFFEE);
            assertThat(cart.total()).isEqualTo(COFFEE);
            cart.add("CAF-0001", 9, COFFEE); // 10 unidades: entra el 5 %
            assertThat(cart.total()).isEqualTo(Money.mxn(114_000));
        }

        @Test
        void eachTestGetsAFreshCart() {
            assertThat(cart.lines()).isEmpty(); // aunque otra prueba haya agregado cosas al suyo
        }
    }
}
