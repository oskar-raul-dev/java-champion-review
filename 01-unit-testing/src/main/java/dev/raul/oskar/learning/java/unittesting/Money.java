package dev.raul.oskar.learning.java.unittesting;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/**
 * Un monto en centavos con su moneda: la versión mínima del {@code Money} de la Tienda, suficiente para practicar
 * pruebas (la completa, con {@code BigDecimal} y reparto sin perder centavos, está en {@code basics}).
 */
public record Money(long cents, Currency currency) {

    public static final Currency MXN = Currency.getInstance("MXN");

    public Money {
        if (currency == null) {
            throw new NullPointerException("currency");
        }
    }

    public static Money mxn(long cents) {
        return new Money(cents, MXN);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(cents, other.cents), currency);
    }

    public Money times(int quantity) {
        return new Money(Math.multiplyExact(cents, quantity), currency);
    }

    public boolean isZero() {
        return cents == 0;
    }

    /** {@code $1,234.50 MXN}: con separador de miles, dos decimales y el código ISO al final. */
    public String format() {
        NumberFormat f = NumberFormat.getNumberInstance(Locale.US);
        f.setMinimumFractionDigits(2);
        f.setMaximumFractionDigits(2);
        return "$" + f.format(cents / 100.0) + " " + currency.getCurrencyCode();
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("monedas distintas: " + currency + " y " + other.currency);
        }
    }
}
