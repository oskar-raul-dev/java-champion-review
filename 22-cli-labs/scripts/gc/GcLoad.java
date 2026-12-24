import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

/** Una carga fija: mucha basura de vida corta sobre 20 MB que sobreviven. Compila para Java 8 y corre en todas. */
public final class GcLoad {

    private GcLoad() {
    }

    public static void main(String[] args) {
        byte[][] alive = new byte[20 * 1024][];
        long start = System.nanoTime();
        for (int i = 0; i < 3_000_000; i++) {
            alive[i % alive.length] = new byte[1024];
        }
        long total = (System.nanoTime() - start) / 1_000_000;
        long count = 0;
        long time = 0;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            // ZGC y Shenandoah publican aparte sus ciclos, que no detienen la app, y sus pausas
            if (!gc.getName().contains("Cycles") && !gc.getName().contains("Concurrent")) {
                count += gc.getCollectionCount();
                time += gc.getCollectionTime();
            }
        }
        System.out.println(total + " " + count + " " + time);
    }
}
