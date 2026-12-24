package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.interpreter.guest.Arithmetic;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 2: la pila de operandos y las variables locales. */
@Tag("boss")
class Milestone2Test {

    @Test
    void addsTwoNumbersInFourInstructions() {
        Interpreter interpreter = Guests.interpreter();
        assertThat(Guests.run(interpreter, Arithmetic.class, "add", 2, 3)).isEqualTo(5);
        assertThat(interpreter.executed()).isEqualTo(4);
        Guests.run(interpreter, Arithmetic.class, "add", 2, 3);
        assertThat(interpreter.executed()).isEqualTo(8);
    }

    @Test
    void intsOverflowAndShift() {
        Guests.assertSame(Arithmetic.class, "add", Integer.MAX_VALUE, 1);
        Guests.assertSame(Arithmetic.class, "mix", 123_456, -789);
        Guests.assertSame(Arithmetic.class, "mix", -1, 0);
    }

    @Test
    void longsTakeTwoSlots() {
        Guests.assertSame(Arithmetic.class, "longs", -9_876_543_210L, 3);
        Guests.assertSame(Arithmetic.class, "longs", 5L, 67); // el desplazamiento se toma módulo 64
        Guests.assertSame(Arithmetic.class, "chained", 41L);
    }

    @Test
    void floatingPointFollowsIeee() {
        Guests.assertSame(Arithmetic.class, "doubles", 10.5, 0.3f);
        Guests.assertSame(Arithmetic.class, "doubles", 1.0, 0f);
        Guests.assertSame(Arithmetic.class, "toInt", Double.NaN); // 0
        Guests.assertSame(Arithmetic.class, "toInt", 1e20); // Integer.MAX_VALUE
    }

    @Test
    void smallTypesAreIntsUntilTheyLeave() {
        Guests.assertSame(Arithmetic.class, "narrow", 70_000);
        Guests.assertSame(Arithmetic.class, "yes"); // Boolean, no 1
        Guests.assertSame(Arithmetic.class, "next", 'a');
    }
}
