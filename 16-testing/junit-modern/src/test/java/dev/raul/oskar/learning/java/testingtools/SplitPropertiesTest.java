package dev.raul.oskar.learning.java.testingtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

/**
 * Propiedades de {@link Split#evenly} con jqwik (un motor propio de la JUnit Platform, junto a Jupiter): cada
 * {@code @Property} corre con 1,000 entradas generadas y, si falla, reduce el contraejemplo al más pequeño
 * (<em>shrinking</em>). El nombre termina en {@code Test} para que Surefire la incluya; la corre el motor de jqwik.
 */
class SplitPropertiesTest {

    @Property
    void thePartsAddUpToTheTotal(@ForAll @LongRange(max = 10_000_000) long cents, @ForAll @IntRange(min = 1, max = 50) int parts) {
        assertThat(Arrays.stream(Split.evenly(cents, parts)).sum()).isEqualTo(cents);
    }

    @Property
    void noPartDiffersByMoreThanOneCent(@ForAll @LongRange(max = 10_000_000) long cents, @ForAll @IntRange(min = 1, max = 50) int parts) {
        long[] split = Split.evenly(cents, parts);
        long max = Arrays.stream(split).max().orElseThrow();
        long min = Arrays.stream(split).min().orElseThrow();
        assertThat(max - min).isLessThanOrEqualTo(1);
    }

    @Property
    void thereAreAsManyPartsAsAskedAndNoneIsNegative(@ForAll @LongRange(max = 10_000_000) long cents, @ForAll @IntRange(min = 1, max = 50) int parts) {
        long[] split = Split.evenly(cents, parts);
        assertThat(split).hasSize(parts);
        assertThat(Arrays.stream(split).min().orElseThrow()).isNotNegative();
    }
}
