package dev.raul.oskar.learning.java.patterns;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import dev.raul.oskar.learning.java.patterns.Expr.Add;
import dev.raul.oskar.learning.java.patterns.Expr.Mul;
import dev.raul.oskar.learning.java.patterns.Expr.Neg;
import dev.raul.oskar.learning.java.patterns.Expr.Num;
import dev.raul.oskar.learning.java.patterns.Orders.Address;
import dev.raul.oskar.learning.java.patterns.Orders.Country;
import dev.raul.oskar.learning.java.patterns.Orders.Customer;
import dev.raul.oskar.learning.java.patterns.Orders.Order;
import java.io.StringWriter;
import java.net.URI;
import java.time.DayOfWeek;
import java.util.List;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PatternsTest {

    /** Compila un archivo en memoria y devuelve los diagnósticos de javac ("" si compiló). */
    static String compile(String className, String source) {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///" + className + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        StringWriter out = new StringWriter();
        boolean ok = javac.getTask(out, null, null, List.of("-d", System.getProperty("java.io.tmpdir") + "/patterns-test"),
                null, List.of(file)).call();
        return ok ? "" : out.toString();
    }

    @Nested
    class SwitchExpressions {

        @Test
        void theOldSwitchFallsThroughWhenABreakIsMissing() {
            assertThat(Switches.deliveryDaysOld(DayOfWeek.SATURDAY)).isEqualTo(1); // el error: debía ser 2
            assertThat(Switches.deliveryDays(DayOfWeek.SATURDAY)).isEqualTo(2);
        }

        @ParameterizedTest
        @EnumSource(DayOfWeek.class)
        void bothAgreeOnEveryOtherDay(DayOfWeek day) {
            if (day != DayOfWeek.SATURDAY) {
                assertThat(Switches.deliveryDays(day)).isEqualTo(Switches.deliveryDaysOld(day));
            }
        }

        @Test
        void yieldReturnsFromABlock() {
            assertThat(Switches.shippingLabel("US", 500)).isEqualTo("International Light (US)");
            assertThat(Switches.shippingLabel("MX", 5_000)).isEqualTo("Paquetería");
            assertThatIllegalArgumentException().isThrownBy(() -> Switches.shippingLabel("FR", 1));
        }

        @Test
        void aSwitchExpressionOverAnEnumMustBeExhaustive() {
            String missing = compile("Partial", """
                    class Partial {
                        int f(java.time.DayOfWeek d) {
                            return switch (d) { case MONDAY -> 1; case TUESDAY -> 2; };
                        }
                    }
                    """);
            assertThat(missing).contains("the switch expression does not cover all possible input values");
        }
    }

    @Nested
    class PatternMatching {

        @Test
        void recordPatternsAndGuardsPickTheFee() {
            assertThat(Payments.feeCents(new Payments.Card("VISA", "4242", true), 100_000)).isEqualTo(4_500);
            assertThat(Payments.feeCents(new Payments.Card("AMEX", "0005", false), 100_000)).isEqualTo(3_500);
            assertThat(Payments.feeCents(new Payments.Card("VISA", "4242", false), 100_000)).isEqualTo(2_900);
            assertThat(Payments.feeCents(new Payments.Transfer("BBVA", "012180001234567891"), 100_000)).isEqualTo(500);
            assertThat(Payments.feeCents(new Payments.Cash(), 100_000)).isZero();
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> Payments.feeCents(new Payments.Transfer("BBVA", "123"), 100_000));
        }

        @Test
        void caseNullOrANullPointerException() {
            assertThat(Payments.describe(null)).isEqualTo("sin medio de pago");
            assertThatNullPointerException().isThrownBy(() -> Payments.feeCents(null, 100)); // sin case null
        }

        @Test
        void instanceofPatternBindsOnlyWhereItMatched() {
            assertThat(Payments.isInternationalCard(new Payments.Card("VISA", "1", true))).isTrue();
            assertThat(Payments.isInternationalCard(new Payments.Cash())).isFalse();
            assertThat(Payments.isInternationalCard("tarjeta")).isFalse();
        }

        @Test
        void aMissingSubtypeDoesNotCompile() {
            String errors = compile("Fees", """
                    sealed interface M permits A, B {}
                    record A() implements M {}
                    record B() implements M {}
                    class Fees {
                        int f(M m) { return switch (m) { case A a -> 1; }; }
                    }
                    """);
            assertThat(errors).contains("the switch expression does not cover all possible input values");
        }

        @Test
        void aGeneralCaseBeforeASpecificOneIsDominated() {
            String errors = compile("Dominated", """
                    class Dominated {
                        String f(Object o) {
                            return switch (o) { case CharSequence c -> "texto"; case String s -> "string"; default -> "?"; };
                        }
                    }
                    """);
            assertThat(errors).contains("this case label is dominated by a preceding case label");
        }

        @Test
        void nestedRecordPatternsReplaceGetterChains() {
            var mx = new Address("CDMX", Country.MX);
            var us = new Address("Austin", Country.US);
            List<Order> orders = List.of(
                    new Order(new Customer("Ana", us, true), 1_000),
                    new Order(new Customer("Beto", mx, false), 60_000),
                    new Order(new Customer("Caro", mx, false), 10_000),
                    new Order(new Customer("Dan", us, false), 10_000));
            assertThat(orders).extracting(Orders::shippingCents).containsExactly(0L, 0L, 9_900L, 29_900L);
            assertThat(orders).allSatisfy(o -> assertThat(Orders.shippingCents(o)).isEqualTo(Orders.shippingCentsOld(o)));
        }
    }

    @Nested
    class DataOrientedProgramming {

        private final Expr expr = new Add(new Mul(new Num(3), new Num(1)), new Neg(new Neg(new Num(4))));

        @Test
        void evaluateShowAndSimplifyAreJustFunctions() {
            assertThat(Expr.eval(expr)).isEqualTo(7);
            assertThat(Expr.show(expr)).isEqualTo("(3 × 1 + −−4)");
            Expr simple = Expr.simplify(expr);
            assertThat(simple).isEqualTo(new Add(new Num(3), new Num(4))); // records: igualdad por contenido
            assertThat(Expr.eval(simple)).isEqualTo(Expr.eval(expr));
        }

        @Test
        void simplificationRules() {
            assertThat(Expr.simplify(new Mul(new Num(9), new Num(0)))).isEqualTo(new Num(0));
            assertThat(Expr.simplify(new Add(new Num(0), new Num(5)))).isEqualTo(new Num(5));
            assertThat(Expr.simplify(new Neg(new Num(2)))).isEqualTo(new Neg(new Num(2)));
        }

        @Test
        void overflowIsDetected() {
            Expr big = new Mul(new Num(Long.MAX_VALUE), new Num(2));
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> Expr.eval(big)).isInstanceOf(ArithmeticException.class);
        }
    }
}
