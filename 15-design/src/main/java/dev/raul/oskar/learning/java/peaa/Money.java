package dev.raul.oskar.learning.java.peaa;

/**
 * <b>Value Object</b> y <b>Money</b> (PEAA): un valor sin identidad, inmutable, que se compara por contenido. Dos
 * {@code Money} de 12,000 MXN son el mismo valor aunque sean objetos distintos; dos productos con el mismo precio
 * siguen siendo dos productos (entidades, con identidad).
 */
public record Money(long cents, String currency) {

    public Money {
        if (cents < 0) {
            throw new IllegalArgumentException("monto negativo: " + cents);
        }
    }

    public static Money mxn(long cents) {
        return new Money(cents, "MXN");
    }

    public Money percentOff(int percent) {
        return new Money(cents * (100 - percent) / 100, currency);
    }
}
