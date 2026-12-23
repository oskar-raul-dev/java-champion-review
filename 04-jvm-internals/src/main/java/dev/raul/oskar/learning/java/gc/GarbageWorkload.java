package dev.raul.oskar.learning.java.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * La carga de las pruebas, para correr en una JVM hija: muchos objetos de vida corta (la hipótesis generacional:
 * casi todo muere joven) y una ventana de objetos que viven un rato. Al final imprime cuánto tardó y los
 * recolectores que reporta {@code GarbageCollectorMXBean}, una línea por bean ({@code collector: <nombre> <cuenta>}).
 */
public final class GarbageWorkload {

    private GarbageWorkload() {
    }

    /** Argumentos opcionales: cantidad de asignaciones de 1 KB y tamaño de la ventana retenida. */
    public static void main(String[] args) {
        int allocations = args.length > 0 ? Integer.parseInt(args[0]) : 2_000_000;
        int window = args.length > 1 ? Integer.parseInt(args[1]) : 2_000;
        long start = System.nanoTime();
        long checksum = run(allocations, window);
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println("workload: " + allocations + " KB en " + millis + " ms (checksum " + checksum + ")");
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("collector: " + gc.getName() + " " + gc.getCollectionCount());
        }
    }

    static long run(int allocations, int window) {
        Deque<byte[]> retained = new ArrayDeque<>();
        long checksum = 0;
        for (int i = 0; i < allocations; i++) {
            byte[] chunk = new byte[1024];
            chunk[i % chunk.length] = (byte) i;
            checksum += chunk[i % chunk.length]; // que el JIT no elimine la asignación
            if (i % 100 == 0) { // uno de cada cien vive un rato
                retained.addLast(chunk);
                if (retained.size() > window) {
                    retained.removeFirst();
                }
            }
        }
        return checksum + retained.size();
    }
}
