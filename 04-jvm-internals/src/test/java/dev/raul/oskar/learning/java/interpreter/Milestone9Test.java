package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.interpreter.guest.Finale;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 9: programas completos. */
@Tag("boss")
class Milestone9Test {

    @Test
    void eightQueensInReasonableTime() {
        Interpreter interpreter = Guests.interpreter();
        Object solutions = Assertions.assertTimeout(Duration.ofSeconds(20),
                () -> Guests.run(interpreter, Finale.class, "queens", 8));
        assertThat(solutions).isEqualTo(92);
        assertThat(interpreter.executed()).isGreaterThan(1_000_000);
    }

    @Test
    void aReportOfTheShop() {
        Guests.assertSame(Finale.class, "topSales", """
                CAF-0001,2,120
                TAZ-0002,1,90
                CAF-0001,1,120
                FIL-0003,10,35
                """, 2);
    }

    @Test
    void anInterpreterInsideTheInterpreter() {
        // Hola, en un lenguaje de ocho instrucciones
        String program = "++++++++[>+++++++++>++++++++++++++>++++++++++++<<<-]>.>-.>++++++++++++.-----------.";
        Guests.assertSame(Finale.class, "tape", program);
    }
}
