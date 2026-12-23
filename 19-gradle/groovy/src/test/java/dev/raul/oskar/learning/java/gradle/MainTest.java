package dev.raul.oskar.learning.java.gradle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void mainRunsWithoutErrors() {
        assertThatCode(() -> Main.main(new String[] {"100"})).doesNotThrowAnyException();
    }

    @Test
    void theBuildPassesTheTaxRateAsASystemProperty() {
        int iva = Integer.parseInt(System.getProperty("tienda.iva"));
        assertThat(Main.withTax(32_500, iva)).isEqualTo(37_700);
    }
}
