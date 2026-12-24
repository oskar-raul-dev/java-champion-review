package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.interpreter.guest.Flow;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 🐉 Hito 3: saltos. */
@Tag("boss")
class Milestone3Test {

    @Test
    void loops() {
        Guests.assertSame(Flow.class, "gcd", 1_071, 462);
        Guests.assertSame(Flow.class, "primes", 1_000);
        Guests.assertSame(Flow.class, "isLeap", 1900L);
        Guests.assertSame(Flow.class, "isLeap", 2000L);
    }

    @ParameterizedTest
    @ValueSource(ints = {-500, 0, 1, 2, 3, 4, 5, 200, 40_000, Integer.MIN_VALUE})
    void bothKindsOfSwitch(int value) {
        Guests.assertSame(Flow.class, "dense", value); // tableswitch
        Guests.assertSame(Flow.class, "sparse", value); // lookupswitch
    }

    @Test
    void nanIsNeitherLessNorGreater() {
        Guests.assertSame(Flow.class, "compare", 1.0, 2.0);
        Guests.assertSame(Flow.class, "compare", 2.0, 2.0);
        Guests.assertSame(Flow.class, "compare", Double.NaN, 2.0);
    }

    @Test
    void anEndlessLoopRunsOutOfBudget() {
        Interpreter interpreter = new Interpreter(Guests::bytes, new Interpreter.Limits(10_000, 100));
        assertThatThrownBy(() -> Guests.run(interpreter, Flow.class, "forever"))
                .isInstanceOf(BudgetExceededException.class);
    }
}
