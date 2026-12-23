package dev.raul.oskar.learning.java.collections;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Comparar y ordenar: el comparador con resta que se desborda, los combinadores de {@code Comparator} [8] y la
 * estabilidad de TimSort.
 */
public final class Ordering {

    private Ordering() {
    }

    /** El clásico roto: {@code a - b} se desborda y da el signo equivocado con valores lejanos. */
    public static final Comparator<Integer> BY_SUBTRACTION = (a, b) -> a - b;

    /** El correcto. */
    public static final Comparator<Integer> BY_COMPARE = Integer::compare;

    public record Product(String sku, String category, long priceCents) {
    }

    /** Categoría ascendente, precio descendente y SKU para desempatar: un orden total y legible. */
    public static final Comparator<Product> CATALOG_ORDER = Comparator.comparing(Product::category)
            .thenComparing(Product::priceCents, Comparator.reverseOrder())
            .thenComparing(Product::sku);

    /** {@code List.sort} usa TimSort, que es estable: los iguales conservan su orden relativo. */
    public static List<Product> sortByCategoryOnly(List<Product> products) {
        List<Product> copy = new ArrayList<>(products);
        copy.sort(Comparator.comparing(Product::category));
        return copy;
    }
}
