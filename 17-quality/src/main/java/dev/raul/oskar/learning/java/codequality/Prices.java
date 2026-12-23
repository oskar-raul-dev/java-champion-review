package dev.raul.oskar.learning.java.codequality;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Precios de la Tienda escritos como los quieren las herramientas: {@code BigDecimal} desde un {@code String} (nunca
 * desde un {@code double}), nulidad explícita con JSpecify y sin ramas inútiles. Sus versiones con olores están en
 * {@code src/test/resources/codequality/}.
 */
public final class Prices {

    private static final BigDecimal VAT = new BigDecimal("0.16");

    private final Map<String, BigDecimal> catalog;

    public Prices(Map<String, BigDecimal> catalog) {
        this.catalog = Map.copyOf(catalog);
    }

    /** El precio de un SKU, o {@code null} si no está: el tipo lo dice, y NullAway obliga a revisarlo. */
    public @Nullable BigDecimal priceOf(String sku) {
        return catalog.get(sku);
    }

    /** El precio con IVA; un SKU desconocido es un error, no un {@code NullPointerException}. */
    public BigDecimal withVat(String sku) {
        BigDecimal price = priceOf(sku);
        if (price == null) {
            throw new IllegalArgumentException("SKU desconocido: " + sku);
        }
        return price.add(price.multiply(VAT)).setScale(2, RoundingMode.HALF_EVEN);
    }

    /** Un monto escrito por una persona ("12.50"): desde el texto, sin pasar por {@code double}. */
    public static BigDecimal parse(String amount) {
        return new BigDecimal(amount.strip()).setScale(2, RoundingMode.HALF_EVEN);
    }
}
