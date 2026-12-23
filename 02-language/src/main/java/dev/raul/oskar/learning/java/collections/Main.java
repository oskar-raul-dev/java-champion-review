package dev.raul.oskar.learning.java.collections;

import java.util.List;

/**
 * Recorrido corto de la lección {@code collections}. Los casos completos están en {@code CollectionsTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== HashMap por dentro ==");
        System.out.println("hash(\"hola\") perturbado: " + HashMapInternals.spread("hola")
                + ", cubo en tabla de 16: " + HashMapInternals.bucketIndex("hola", 16));
        System.out.println("tabla para 100 elementos: " + HashMapInternals.tableSizeForExpected(100) + " cubos");
        System.out.println("colisiones con 3 bloques: " + HashMapInternals.collidingStrings(3));

        System.out.println("== LRU ==");
        LruCache<String, Integer> lru = new LruCache<>(2);
        lru.put("a", 1);
        lru.put("b", 2);
        lru.get("a");
        lru.put("c", 3);
        System.out.println("después de leer a y meter c: " + lru.keySet());

        System.out.println("== Consultas ==");
        var sales = List.of(new ShopQueries.Sale("ELE-0001", "ELE", 5), new ShopQueries.Sale("HOG-0002", "HOG", 9),
                new ShopQueries.Sale("ELE-0001", "ELE", 7));
        var units = ShopQueries.unitsBySku(sales);
        System.out.println("unidades: " + units + ", top 1: " + ShopQueries.topK(units, 1));
        System.out.println("banda de $1,999.00: " + ShopQueries.band(199_900));

        System.out.println("== Comparadores ==");
        System.out.println("resta con MIN_VALUE y 1: " + Ordering.BY_SUBTRACTION.compare(Integer.MIN_VALUE, 1));
    }
}
