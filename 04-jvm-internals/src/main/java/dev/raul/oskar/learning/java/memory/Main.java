package dev.raul.oskar.learning.java.memory;

/**
 * Recorrido corto de la lección {@code memory}. Los casos completos están en {@code MemoryTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== Tamaños con JOL ==");
        System.out.println("Empty " + ObjectSizes.shallowSize(ObjectSizes.Empty.class) + " B, OneByte "
                + ObjectSizes.shallowSize(ObjectSizes.OneByte.class) + " B, Price "
                + ObjectSizes.shallowSize(ObjectSizes.Price.class) + " B, Integer "
                + ObjectSizes.shallowSize(Integer.class) + " B");
        long[] sizes = ObjectSizes.boxedListVersusPrimitiveArray(1_000);
        System.out.println("1 000 números: ArrayList<Integer> " + sizes[0] + " B, int[] " + sizes[1] + " B");
        System.out.println(ObjectSizes.layout(new ObjectSizes.Price()));

        System.out.println("== Áreas de memoria ==");
        MemoryAreas.pools().forEach(p -> System.out.println("  " + (p.heap() ? "heap    " : "no heap ") + p.name()));
        System.out.println("GC: " + MemoryAreas.garbageCollectors() + ", heap máximo: "
                + MemoryAreas.maxHeapBytes() / (1024 * 1024) + " MB");
    }
}
