package dev.raul.oskar.learning.java.interpreter;

import dev.raul.oskar.learning.java.interpreter.guest.Host;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 6: arreglos y puente con el anfitrión. */
@Tag("boss")
class Milestone6Test {

    @Test
    void arrays() {
        Guests.assertSame(Host.class, "sieve", 500);
        Guests.assertSame(Host.class, "matrix", 6);
        Guests.assertSame(Host.class, "sorted", new int[] {5, -1, 3, 3, 0});
    }

    @Test
    void callsToTheJdk() {
        Guests.assertSame(Host.class, "build", "Ana", '!', true); // append(char) y append(boolean), no append(int)
        Guests.assertSame(Host.class, "count", "a b a c a b");
    }

    @Test
    void boxesKeepTheirType() {
        Guests.assertSame(Host.class, "boxes");
    }

    @Test
    void switchOnStrings() {
        for (String day : new String[] {"lunes", "martes", "Aa", "BB", "jueves de fiesta"}) {
            Guests.assertSame(Host.class, "onString", day);
        }
    }
}
