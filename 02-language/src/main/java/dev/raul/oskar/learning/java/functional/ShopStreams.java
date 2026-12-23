package dev.raul.oskar.learning.java.functional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Consultas de la Tienda con streams y colectores: agrupar, contar, estadísticas, {@code teeing} [12],
 * {@code toMap} con llaves duplicadas, y las operaciones de 9 a 16.
 */
public final class ShopStreams {

    private ShopStreams() {
    }

    public record Order(String id, String customer, String category, long totalCents) {
    }

    /** Ventas por categoría, ordenadas por nombre de categoría. */
    public static Map<String, Long> totalByCategory(List<Order> orders) {
        return orders.stream().collect(Collectors.groupingBy(Order::category, TreeMap::new,
                Collectors.summingLong(Order::totalCents)));
    }

    /** Pedidos por cliente, contados. */
    public static Map<String, Long> ordersPerCustomer(List<Order> orders) {
        return orders.stream().collect(Collectors.groupingBy(Order::customer, TreeMap::new, Collectors.counting()));
    }

    /** {@code teeing} [12]: el pedido más barato y el más caro en una sola pasada. */
    public static String cheapestAndMostExpensive(List<Order> orders) {
        return orders.stream().collect(Collectors.teeing(
                Collectors.minBy(java.util.Comparator.comparingLong(Order::totalCents)),
                Collectors.maxBy(java.util.Comparator.comparingLong(Order::totalCents)),
                (min, max) -> min.map(Order::id).orElse("-") + ".." + max.map(Order::id).orElse("-")));
    }

    /** {@code toMap} sin función de mezcla lanza {@code IllegalStateException} con una llave repetida. */
    public static Map<String, String> lastOrderByCustomer(List<Order> orders, boolean merge) {
        return merge
                ? orders.stream().collect(Collectors.toMap(Order::customer, Order::id, (first, second) -> second, TreeMap::new))
                : orders.stream().collect(Collectors.toMap(Order::customer, Order::id));
    }

    /** {@code takeWhile} y {@code dropWhile} [9]: cortan en el primer elemento que no cumple, no filtran. */
    public static List<List<Long>> takeAndDropWhile(List<Long> amounts, long limit) {
        return List.of(amounts.stream().takeWhile(a -> a < limit).toList(),
                amounts.stream().dropWhile(a -> a < limit).toList());
    }

    /** {@code iterate} con predicado [9]: como un {@code for} con condición. */
    public static List<Integer> powersOfThreeBelow(int limit) {
        return Stream.iterate(1, x -> x < limit, x -> x * 3).toList();
    }

    /** {@code mapMulti} [16]: cero o más salidas por elemento, sin crear streams intermedios como {@code flatMap}. */
    public static List<String> skusOfLines(List<List<String>> orderLines) {
        return orderLines.stream().<String>mapMulti((lines, sink) -> lines.forEach(sink)).toList();
    }

    /** {@code Stream.toList()} [16] es inmutable; {@code Collectors.toList()} no promete nada (hoy, un {@code ArrayList}). */
    public static List<String> immutableList(List<String> skus) {
        return skus.stream().map(Function.identity()).toList();
    }
}
