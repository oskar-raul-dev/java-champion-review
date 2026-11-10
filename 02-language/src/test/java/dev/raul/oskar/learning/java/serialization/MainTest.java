package dev.raul.oskar.learning.java.serialization;

import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

/**
 * Prueba mínima de la lección {@code serialization}: el {@code Main} corre sin errores.
 */
class MainTest {

    @Test
    void mainRunsWithoutErrors() {
        assertThatCode(() -> Main.main(new String[0])).doesNotThrowAnyException();
    }
}
