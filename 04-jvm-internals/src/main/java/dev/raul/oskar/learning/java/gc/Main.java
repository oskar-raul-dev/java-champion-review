package dev.raul.oskar.learning.java.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Recorrido de la lección {@code gc}: qué recolectores trae esta JDK, cuál eligió la JVM, la misma carga con cada
 * uno (en JVMs hijas) y qué pasa con los flags de Java 8.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int feature = Runtime.version().feature();
        System.out.println("Java " + feature + ", recolector de esta JVM:");
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("  " + gc.getName());
        }

        System.out.println("\nLa misma carga (2 millones de objetos de 1 KB, heap de 256 MB) con cada recolector:");
        for (GcKind kind : GcKind.values()) {
            if (!kind.availableIn(feature) || kind == GcKind.EPSILON) {
                continue;
            }
            List<String> flags = new ArrayList<>(kind.flags(feature));
            flags.addAll(List.of("-Xmx256m", "-Xlog:gc"));
            ChildJvm.Result result = ChildJvm.run(Jdks.current().home(), flags, GarbageWorkload.class.getName());
            if (result.exitCode() != 0) {
                System.out.printf("  %-10s no disponible en esta build%n", kind);
                continue;
            }
            GcLog.Summary s = GcLog.summarize(result.lines());
            System.out.printf("  %-10s %3d ciclos, %3d pausas: total %6.2f ms, máxima %5.2f ms; %2d stalls (%6.2f ms); %4d ms%n",
                    kind, s.collections(), s.pauses(), s.totalPauseMillis(), s.maxPauseMillis(),
                    s.allocationStalls(), s.stallMillis(), result.elapsed().toMillis());
        }

        System.out.println("\nFlags de Java 8 en Java " + feature + ":");
        FlagMigration.checkAll(Jdks.current().home(), FlagMigration.JAVA8_FLAGS)
                .forEach((flag, verdict) -> System.out.printf("  %-32s %s%n", flag, verdict));
    }
}
