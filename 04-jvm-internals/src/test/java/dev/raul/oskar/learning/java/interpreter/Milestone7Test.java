package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import dev.raul.oskar.learning.java.interpreter.guest.Failures;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 🐉 Hito 7: excepciones. */
@Tag("boss")
class Milestone7Test {

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8})
    void theFirstMatchingHandlerWins(int kind) {
        Guests.assertSame(Failures.class, "caught", kind);
    }

    @Test
    void finallyRunsOnEveryWayOut() {
        Guests.assertSame(Failures.class, "order", false);
        Guests.assertSame(Failures.class, "order", true);
    }

    @Test
    void anUncaughtExceptionLeavesWithItsGuestTrace() {
        GuestException thrown = catchThrowableOfType(GuestException.class,
                () -> Guests.run(Guests.interpreter(), Failures.class, "outer"));
        assertThat(thrown).hasCauseInstanceOf(IllegalArgumentException.class);
        assertThat(thrown.getCause()).hasMessage("sin nadie que la atrape");
        assertThat(thrown.guestTrace())
                .containsExactly(Failures.class.getName() + ".inner", Failures.class.getName() + ".outer");
    }

    @Test
    void aGuestCanCatchItsStackOverflow() {
        assertThat(Guests.run(Guests.interpreter(), Failures.class, "overflow")).isEqualTo(-1);
    }

    @Test
    void aGuestCannotCatchItsBudget() {
        Interpreter interpreter = new Interpreter(Guests::bytes, new Interpreter.Limits(10_000, 100));
        assertThatThrownBy(() -> Guests.run(interpreter, Failures.class, "unstoppable"))
                .isInstanceOf(BudgetExceededException.class);
    }
}
