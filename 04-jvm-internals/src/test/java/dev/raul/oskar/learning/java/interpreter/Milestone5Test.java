package dev.raul.oskar.learning.java.interpreter;

import dev.raul.oskar.learning.java.interpreter.guest.Shapes;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 5: objetos. */
@Tag("boss")
class Milestone5Test {

    @Test
    void theObjectDecidesWhichMethodRuns() {
        Guests.assertSame(Shapes.class, "polymorphic", 7);
    }

    @Test
    void fieldsAndReferences() {
        Guests.assertSame(Shapes.class, "reversed", 6);
    }

    @Test
    void typeChecks() {
        Guests.assertSame(Shapes.class, "types");
    }

    @Test
    void constructorsAndStaticsOfAnotherClass() {
        Guests.assertSame(Shapes.class, "created");
    }
}
