package dev.raul.oskar.learning.java.collections;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * Consultas de la Tienda con la colección adecuada: frecuencias con {@code merge}, agrupaciones con
 * {@code computeIfAbsent}, top-k con un {@code PriorityQueue} y rangos de precio con {@code TreeMap}.
 */
public final class ShopQueries {

    private ShopQueries() {
    }

    public record Sale(String sku, String category, int units) {
    }

    /** Unidades vendidas por SKU: {@code merge} crea o suma en una sola búsqueda. */
    public static Map<String, Integer> unitsBySku(List<Sale> sales) {
        Map<String, Integer> totals = new TreeMap<>();
        for (Sale s : sales) {
            totals.merge(s.sku(), s.units(), Integer::sum);
        }
        return totals;
    }

    /** SKUs por categoría: {@code computeIfAbsent} crea la lista la primera vez. */
    public static Map<String, List<String>> skusByCategory(List<Sale> sales) {
        Map<String, List<String>> groups = new TreeMap<>();
        for (Sale s : sales) {
            List<String> skus = groups.computeIfAbsent(s.category(), c -> new ArrayList<>());
            if (!skus.contains(s.sku())) {
                skus.add(s.sku());
            }
        }
        return groups;
    }

    /**
     * Los {@code k} SKUs más vendidos en O(n log k): un min-heap de tamaño {@code k} cuya raíz es el peor de los
     * mejores; cada candidato que la supera la reemplaza. Ordenar todo sería O(n log n).
     */
    public static List<String> topK(Map<String, Integer> unitsBySku, int k) {
        Comparator<Map.Entry<String, Integer>> byUnits =
                Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder()));
        PriorityQueue<Map.Entry<String, Integer>> heap = new PriorityQueue<>(byUnits);
        for (Map.Entry<String, Integer> e : unitsBySku.entrySet()) {
            heap.offer(e);
            if (heap.size() > k) {
                heap.poll(); // saca el menor
            }
        }
        List<String> result = new ArrayList<>(heap.size());
        while (!heap.isEmpty()) {
            result.add(heap.poll().getKey());
        }
        return result.reversed(); // [21]: de mayor a menor
    }

    /** Bandas de precio en centavos: la banda de un precio es la mayor cota que no lo supera ({@code floorEntry}). */
    public static final NavigableMap<Long, String> PRICE_BANDS = new TreeMap<>(Map.of(
            0L, "económico", 50_000L, "medio", 200_000L, "premium", 1_000_000L, "lujo"));

    public static String band(long priceCents) {
        if (priceCents < 0) {
            throw new IllegalArgumentException("precio negativo: " + priceCents);
        }
        return PRICE_BANDS.floorEntry(priceCents).getValue();
    }
}
