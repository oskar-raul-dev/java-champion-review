package dev.raul.oskar.learning.java.basics;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * Dinero de la tienda ({@code docs/Casos.md}): {@code BigDecimal} con la escala fija de su moneda, para que
 * {@code equals} y {@code compareTo} coincidan ({@code 2.0} y {@code 2.00} son el mismo monto aquí).
 *
 * @param amount   monto con exactamente la escala de la moneda
 * @param currency moneda ISO 4217
 */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

    public static final Currency MXN = Currency.getInstance("MXN");
    public static final Currency USD = Currency.getInstance("USD");

    /** Redondeo por defecto: {@code HALF_EVEN} (bancario), que no sesga hacia arriba al sumar muchos redondeos. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.scale() != currency.getDefaultFractionDigits()) {
            throw new IllegalArgumentException(
                    "escala " + amount.scale() + " distinta de la de " + currency + ": usa Money.of");
        }
    }

    /** Desde texto: {@code Money.of("12.5", MXN)} es {@code 12.50 MXN}. Nunca desde {@code double}. */
    public static Money of(String amount, Currency currency) {
        return new Money(new BigDecimal(amount).setScale(currency.getDefaultFractionDigits(), ROUNDING), currency);
    }

    /** Desde centavos: {@code Money.ofCents(1250, MXN)} es {@code 12.50 MXN}. */
    public static Money ofCents(long cents, Currency currency) {
        return new Money(BigDecimal.valueOf(cents, currency.getDefaultFractionDigits()), currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money times(int quantity) {
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
    }

    /** Aplica un porcentaje (16 para IVA) y redondea a la escala de la moneda con {@code HALF_EVEN}. */
    public Money percent(BigDecimal rate) {
        BigDecimal raw = amount.multiply(rate).divide(BigDecimal.valueOf(100));
        return new Money(raw.setScale(currency.getDefaultFractionDigits(), ROUNDING), currency);
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }

    /**
     * Reparte el monto en {@code parts} partes sin perder centavos: cada parte recibe el cociente y los centavos
     * sobrantes van uno a uno a las primeras.
     */
    public List<Money> allocate(int parts) {
        if (parts <= 0) {
            throw new IllegalArgumentException("parts debe ser positivo: " + parts);
        }
        long cents = amount.movePointRight(currency.getDefaultFractionDigits()).longValueExact();
        long base = Math.floorDiv(cents, parts);
        long remainder = Math.floorMod(cents, parts);
        List<Money> result = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            result.add(ofCents(base + (i < remainder ? 1 : 0), currency));
        }
        return List.copyOf(result);
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency.getCurrencyCode();
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("monedas distintas: " + currency + " y " + other.currency);
        }
    }
}
