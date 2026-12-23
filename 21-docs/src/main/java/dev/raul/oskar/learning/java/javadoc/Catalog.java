package dev.raul.oskar.learning.java.javadoc;

import java.util.Map;
import java.util.Optional;

/**
 * {@summary Consulta precios por SKU y los convierte con IVA.} Un catálogo de precios de solo lectura. El
 * {@code @summary} (o, sin él, la primera oración) es lo que aparece en las tablas de resumen; tiene que ir al
 * principio del comentario.
 *
 * <p>Ejemplo, con un fragmento en línea validado por javadoc:
 * {@snippet :
 * var catalog = new Catalog(Map.of("CAF-0001", new Price(12_000, "MXN")));
 * long total = catalog.withVat("CAF-0001"); // @highlight substring="withVat"
 * }
 *
 * <p>Y uno externo, que vive en {@code snippet-files/CatalogExample.java} y compila como cualquier fuente:
 * {@snippet file="CatalogExample.java" region="uso"}
 *
 * @apiNote Un SKU desconocido no es un error en {@link #priceOf(String)} (devuelve vacío), pero sí en
 *          {@link #withVat(String)}.
 * @implSpec Las búsquedas son {@code O(1)}: el catálogo es una copia inmutable en un {@link Map}.
 * @implNote Esta implementación no cachea los cálculos de IVA.
 * @java 21
 * @see Price
 * @since 1.0
 */
public final class Catalog {

    /** El IVA en porcentaje, {@value}. */
    public static final int VAT_PERCENT = 16;

    private final Map<String, Price> prices;

    /**
     * Crea un catálogo con una copia de los precios.
     *
     * @param prices los precios por SKU; se copian
     */
    public Catalog(Map<String, Price> prices) {
        this.prices = Map.copyOf(prices);
    }

    /**
     * Busca un precio.
     *
     * @param sku el SKU, por ejemplo {@code "CAF-0001"}
     * @return el precio, o vacío si el SKU no está
     */
    public Optional<Price> priceOf(String sku) {
        return Optional.ofNullable(prices.get(sku));
    }

    /**
     * {@return el precio con IVA en centavos} Redondea hacia abajo.
     *
     * @param sku el SKU
     * @throws IllegalArgumentException si el SKU no está en el catálogo
     */
    public long withVat(String sku) {
        Price p = priceOf(sku).orElseThrow(() -> new IllegalArgumentException("SKU desconocido: " + sku));
        return p.cents() + p.cents() * VAT_PERCENT / 100;
    }

    /**
     * El total de varios SKU, sin IVA.
     *
     * @param skus los SKU
     * @return la suma en centavos
     * @deprecated usa {@link #withVat(String)} por SKU; se quitará en 3.0
     */
    @Deprecated(since = "2.0", forRemoval = true)
    public long totalWithoutVat(String... skus) {
        long total = 0;
        for (String sku : skus) {
            total += priceOf(sku).map(Price::cents).orElse(0L);
        }
        return total;
    }
}
