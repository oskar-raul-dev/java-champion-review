package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.interpreter.guest.Calls;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 4: un frame por llamada, y el estado estático. */
@Tag("boss")
class Milestone4Test {

    @Test
    void recursion() {
        Guests.assertSame(Calls.class, "fibonacci", 15);
        Guests.assertSame(Calls.class, "isEven", 101);
    }

    @Test
    void wideArgumentsLandInTheRightSlots() {
        Guests.assertSame(Calls.class, "callsWide");
    }

    @Test
    void staticFieldsStartWithTheClassInitializer() {
        Guests.assertSame(Calls.class, "seed");
        Guests.assertSame(Calls.class, "nothing");
    }

    @Test
    void eachInterpreterHasItsOwnState() {
        Interpreter one = Guests.interpreter();
        assertThat(Guests.run(one, Calls.class, "count")).isEqualTo(2);
        assertThat(Guests.run(one, Calls.class, "count")).isEqualTo(4); // <clinit> corre una sola vez
        assertThat(Guests.run(Guests.interpreter(), Calls.class, "count")).isEqualTo(2);
    }

    @Test
    void endlessRecursionIsAGuestError() {
        Interpreter interpreter = new Interpreter(Guests::bytes, new Interpreter.Limits(1_000_000, 200));
        assertThatThrownBy(() -> Guests.run(interpreter, Calls.class, "endless", 0))
                .isInstanceOf(GuestException.class).hasCauseInstanceOf(StackOverflowError.class);
        assertThat(interpreter.executed()).isLessThan(2_000); // saltó tu límite, no el de la JVM
    }
}
