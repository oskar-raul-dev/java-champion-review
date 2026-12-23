package dev.raul.oskar.learning.java.functional;

import java.util.List;

/**
 * Recorrido corto de la lección {@code functional}. Los casos completos están en {@code FunctionalTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== Lambdas ==");
        System.out.println("method references: " + Lambdas.fourMethodReferences());
        System.out.println("clase de una lambda: " + Lambdas.nonCapturing().getClass().getName()
                + " (oculta: " + Lambdas.nonCapturing().getClass().isHidden() + ")");

        System.out.println("== Streams ==");
        System.out.println("findFirst: " + StreamMechanics.traceFindFirst(List.of("HOG-1", "ELE-2", "ELE-3")));
        System.out.println("sorted: " + StreamMechanics.traceSorted(List.of("B", "C", "A")));

        System.out.println("== Tienda ==");
        var orders = List.of(new ShopStreams.Order("ORD-1", "ana", "ELE", 129_900),
                new ShopStreams.Order("ORD-2", "luis", "HOG", 9_900), new ShopStreams.Order("ORD-3", "ana", "ELE", 49_900));
        System.out.println("por categoría: " + ShopStreams.totalByCategory(orders));
        System.out.println("más barato..más caro: " + ShopStreams.cheapestAndMostExpensive(orders));

        System.out.println("== Parallel ==");
        System.out.println("paralelismo del common pool: " + ParallelStreams.commonPoolParallelism());
        System.out.println("hilos: " + ParallelStreams.threadsUsed(10_000));
    }
}
