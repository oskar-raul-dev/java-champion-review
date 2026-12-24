package dev.raul.oskar.learning.java.interpreter;

import dev.raul.oskar.learning.java.interpreter.guest.Lambdas;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 8: {@code invokedynamic}. */
@Tag("boss")
class Milestone8Test {

    @Test
    void stringConcatenation() {
        Guests.assertSame(Lambdas.class, "concat", "Ana", 30, '!', true, 5L, null);
    }

    @Test
    void lambdasWithAndWithoutCaptures() {
        Guests.assertSame(Lambdas.class, "capturing", 3, 4);
        Guests.assertSame(Lambdas.class, "discounts", 101);
    }

    @Test
    void methodReferences() {
        Guests.assertSame(Lambdas.class, "references", "café");
    }

    @Test
    void theHostCallsBack() {
        Guests.assertSame(Lambdas.class, "stream", List.of("taza", "café", "molinillo", "té"), 4);
    }

    @Test
    void exceptionsCrossTheHost() {
        Guests.assertSame(Lambdas.class, "failing", List.of(5, 0));
        Guests.assertSame(Lambdas.class, "failing", List.of(5, 2));
    }
}
