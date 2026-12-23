package dev.raul.oskar.learning.java.basics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Cada trampa de la lección {@code basics}, demostrada con una prueba.
 */
class BasicsTest {

    @Nested
    class IntegerArithmetic {

        @Test
        void intOverflowIsSilent() {
            assertThat(Integers.silentOverflow(Integer.MAX_VALUE, 1)).isEqualTo(Integer.MIN_VALUE);
        }

        @Test
        void addExactThrowsInsteadOfWrapping() {
            assertThatThrownBy(() -> Integers.exactSum(Integer.MAX_VALUE, 1))
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("integer overflow");
        }

        @Test
        void absOfMinValueIsStillNegative() {
            assertThat(Integers.abs(Integer.MIN_VALUE)).isNegative().isEqualTo(Integer.MIN_VALUE);
            assertThat(Math.absExact(-5)).isEqualTo(5); // [15]: lanzaría con MIN_VALUE
        }

        @Test
        void castBeforeMultiplying() {
            assertThat(Integers.widenBeforeAndAfter(100_000, 100_000)).containsExactly(10_000_000_000L, 1_410_065_408L);
        }

        @Test
        void remainderKeepsTheSignOfTheDividend() {
            assertThat(Integers.remainderAndFloorMod(-7, 3)).containsExactly(-1, 2);
            assertThat(Integers.remainderAndFloorMod(7, -3)).containsExactly(1, -2);
        }

        @Test
        void arithmeticAndLogicalShifts() {
            assertThat(Integers.shifts(-8, 1)).containsExactly(-4, Integer.MAX_VALUE - 3);
            assertThat(Integers.shifts(-8, 28)).containsExactly(-1, 15);
        }

        @Test
        void unsignedViewAndBits() {
            assertThat(Integers.unsigned(-1)).isEqualTo(4_294_967_295L).isEqualTo(Integer.toUnsignedLong(-1));
            assertThat(Integers.bits(255)).containsExactly(8, 24);
            assertThat(Integers.bits(1)).containsExactly(1, 31);
        }

        @Test
        void compoundAssignmentHidesANarrowingCast() {
            assertThat(Integers.compoundAssignment((short) 1, 100_000)).isEqualTo((short) -31_071);
        }

        @Test
        void narrowingConversionsTruncate() {
            assertThat((byte) 200).isEqualTo((byte) -56);
            assertThat((int) 3.99).isEqualTo(3);
            assertThat((int) -3.99).isEqualTo(-3); // hacia cero, no hacia abajo
            assertThat((int) Double.NaN).isZero();
            assertThat((int) 1e20).isEqualTo(Integer.MAX_VALUE); // satura, no desborda
            assertThat(Math.round(-2.5)).isEqualTo(-2L); // redondea hacia +∞ en el empate
        }
    }

    @Nested
    class FloatingPoint {

        @Test
        void pointOneIsNotRepresentable() {
            assertThat(Floats.pointOnePlusPointTwo()).isNotEqualTo(0.3).isEqualTo(0.30000000000000004);
            assertThat(Floats.nearlyEqual(0.1 + 0.2, 0.3, 1e-12)).isTrue();
        }

        @Test
        void nanIsNotEqualToItself() {
            double nan = Double.NaN;
            assertThat(nan == nan).isFalse();
            assertThat(Double.valueOf(nan)).isEqualTo(Double.valueOf(nan)); // equals sí: compara bits
            assertThat(Double.isNaN(0.0 / 0.0)).isTrue();
        }

        @Test
        void negativeZero() {
            assertThat(0.0 == -0.0).isTrue();
            assertThat(Double.valueOf(0.0).equals(-0.0)).isFalse(); // equals distingue el signo
            assertThat(1 / -0.0).isEqualTo(Double.NEGATIVE_INFINITY);
        }

        @Test
        void alertNeverFiresWithNan() {
            assertThat(Floats.alertFires(Double.NaN, 10)).isFalse();
            assertThat(Floats.alertFiresSafely(Double.NaN, 10)).isTrue();
        }

        @Test
        void factorialOverflow() {
            assertThat(Floats.factorialLong(20)).isEqualTo(2_432_902_008_176_640_000L);
            assertThat(Floats.factorialLong(21)).isNegative();
            assertThat(Floats.factorialDouble(170)).isFinite();
            assertThat(Floats.factorialDouble(171)).isInfinite();
        }

        @Test
        void overflowAndUnderflow() {
            assertThat(Math.pow(10, 309)).isInfinite();
            assertThat(Math.exp(-1500)).isZero();
        }

        @Test
        void logarithmsNeverOverflow() {
            assertThat(Floats.log10Factorial(200)).isCloseTo(374.897, within(1e-3));
        }

        @Test
        void poissonInLogSpaceIsStable() {
            assertThat(Floats.poissonNaive(1000, 1000)).isNaN();
            assertThat(Floats.poissonLog(1000, 1000)).isCloseTo(0.0126146, within(1e-6));
            assertThat(Floats.poissonLog(3, 2)).isCloseTo(Floats.poissonNaive(3, 2), within(1e-12));
        }
    }

    @Nested
    class BigDecimals {

        @Test
        void neverBuildFromDouble() {
            BigDecimal[] values = Decimals.fromDouble(0.1);
            assertThat(values[0].toPlainString()).startsWith("0.1000000000000000055511");
            assertThat(values[1]).isEqualTo(new BigDecimal("0.1"));
        }

        @Test
        void equalsComparesScale() {
            assertThat(Decimals.equalsVersusCompareTo("2.0", "2.00")).containsExactly(false, true);
        }

        @Test
        void repeatingDivisionNeedsAScaleOrContext() {
            assertThatThrownBy(() -> Decimals.divideExact(BigDecimal.ONE, BigDecimal.valueOf(3)))
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessageContaining("Non-terminating decimal expansion");
            assertThat(Decimals.divide(BigDecimal.ONE, BigDecimal.valueOf(3), 4, RoundingMode.HALF_EVEN))
                    .isEqualTo(new BigDecimal("0.3333"));
            assertThat(Decimals.divide(BigDecimal.valueOf(100), BigDecimal.valueOf(3), new MathContext(4)))
                    .isEqualTo(new BigDecimal("33.33"));
        }

        @Test
        void halfEvenRoundsToTheEvenNeighbor() {
            assertThat(Decimals.round("2.5", RoundingMode.HALF_EVEN)).isEqualTo(new BigDecimal("2"));
            assertThat(Decimals.round("3.5", RoundingMode.HALF_EVEN)).isEqualTo(new BigDecimal("4"));
            assertThat(Decimals.round("2.5", RoundingMode.HALF_UP)).isEqualTo(new BigDecimal("3"));
        }
    }

    @Nested
    class MoneyValue {

        @Test
        void factoriesNormalizeTheScale() {
            assertThat(Money.of("12.5", Money.MXN)).isEqualTo(Money.ofCents(1250, Money.MXN));
            assertThat(Money.of("2.0", Money.MXN)).isEqualTo(Money.of("2.00", Money.MXN));
            assertThat(Money.of("12.5", Money.MXN)).hasToString("12.50 MXN");
        }

        @Test
        void constructorRejectsTheWrongScale() {
            assertThatThrownBy(() -> new Money(new BigDecimal("2.0"), Money.MXN))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("escala 1");
        }

        @Test
        void arithmetic() {
            Money price = Money.of("19.99", Money.MXN);
            assertThat(price.times(3)).isEqualTo(Money.of("59.97", Money.MXN));
            assertThat(price.plus(price).minus(price)).isEqualTo(price);
            assertThat(price.negate().amount()).isNegative();
        }

        @Test
        void mixingCurrenciesFails() {
            assertThatThrownBy(() -> Money.of("1", Money.MXN).plus(Money.of("1", Money.USD)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("monedas distintas");
        }

        @Test
        void percentRoundsHalfEven() {
            // 16 % de 0.15 = 0.024 → 0.02; 16 % de 0.25 = 0.04 exacto; 50 % de 0.05 = 0.025 → 0.02 (al par)
            assertThat(Money.of("0.15", Money.MXN).percent(BigDecimal.valueOf(16))).isEqualTo(Money.of("0.02", Money.MXN));
            assertThat(Money.of("0.05", Money.MXN).percent(BigDecimal.valueOf(50))).isEqualTo(Money.of("0.02", Money.MXN));
            assertThat(Money.of("0.07", Money.MXN).percent(BigDecimal.valueOf(50))).isEqualTo(Money.of("0.04", Money.MXN));
        }

        @Test
        void allocateWithoutLosingCents() {
            List<Money> parts = Money.of("100", Money.MXN).allocate(3);
            assertThat(parts).containsExactly(
                    Money.of("33.34", Money.MXN), Money.of("33.33", Money.MXN), Money.of("33.33", Money.MXN));
            Money sum = parts.stream().reduce(Money.ofCents(0, Money.MXN), Money::plus);
            assertThat(sum).isEqualTo(Money.of("100", Money.MXN));
        }

        @Test
        void allocateRejectsZeroParts() {
            assertThatThrownBy(() -> Money.of("1", Money.MXN).allocate(0)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void comparableByAmount() {
            assertThat(Money.of("10", Money.MXN)).isLessThan(Money.of("10.01", Money.MXN));
        }
    }

    @Nested
    class Autoboxing {

        @Test
        void integerCacheMakesSmallValuesIdentical() {
            assertThat(Boxing.sameInstance(127)).isTrue();
            assertThat(Boxing.sameInstance(-128)).isTrue();
            assertThat(Boxing.sameInstance(128)).isFalse(); // sin -XX:AutoBoxCacheMax
        }

        @Test
        void equalsBetweenDifferentWrapperTypesIsFalse() {
            assertThat(Boxing.longEqualsInt(127, 127)).isFalse();
        }

        @Test
        void unboxingNullThrows() {
            assertThatThrownBy(() -> Boxing.unbox(null)).isInstanceOf(NullPointerException.class);
        }

        @Test
        void ternaryWithIntUnboxesEvenIntoAnInteger() {
            assertThatThrownBy(() -> Boxing.ternaryUnboxes(true, null)).isInstanceOf(NullPointerException.class);
            assertThat(Boxing.ternarySafe(true, null)).isNull();
        }

        @Test
        void ternaryPromotesIntToDouble() {
            assertThat(Boxing.ternaryPromotes(true)).isEqualTo(1.0).isInstanceOf(Double.class);
        }

        @Test
        void removeByIndexWinsOverRemoveByValue() {
            List<Integer> list = new ArrayList<>(List.of(10, 20, 1, 30));
            assertThat(Boxing.removeOverload(list, 1)).containsExactly(10, 1, 30); // quitó el 20 (posición 1)
        }

        @Test
        void boxedAndPrimitiveSumsAgree() {
            assertThat(Boxing.sumBoxed(10_000)).isEqualTo(Boxing.sumPrimitive(10_000)).isEqualTo(49_995_000L);
        }
    }
}
