package dev.raul.oskar.learning.java.junit;

import org.junit.jupiter.params.converter.ArgumentConversionException;
import org.junit.jupiter.params.converter.TypedArgumentConverter;

/** Convierte el texto de un {@code @CsvSource} ("12.50 MXN") en un {@link Money}. */
public final class MoneyConverter extends TypedArgumentConverter<String, Money> {

    public MoneyConverter() {
        super(String.class, Money.class);
    }

    @Override
    protected Money convert(String source) {
        try {
            return Money.parse(source);
        } catch (RuntimeException e) {
            throw new ArgumentConversionException("no es un monto: " + source, e);
        }
    }
}
