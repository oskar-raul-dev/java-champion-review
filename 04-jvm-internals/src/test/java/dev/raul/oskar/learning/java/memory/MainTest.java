package dev.raul.oskar.learning.java.memory;

import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

/**
 * Prueba mínima de la lección {@code memory}: el {@code Main} corre sin errores.
 */
class MainTest {

    @Test
    void mainRunsWithoutErrors() {
        assertThatCode(() -> Main.main(new String[0])).doesNotThrowAnyException();
    }
}
