package dev.raul.oskar.learning.java.memory;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.util.List;

/**
 * Las áreas de memoria de la JVM, vistas desde dentro con los MXBeans: los pools del heap (que dependen del GC), el
 * metaspace (que reemplazó a PermGen en Java 8) y la code cache segmentada (Java 9, JEP 197).
 */
public final class MemoryAreas {

    private MemoryAreas() {
    }

    public record Pool(String name, boolean heap) {
    }

    public static List<Pool> pools() {
        return ManagementFactory.getMemoryPoolMXBeans().stream()
                .map(p -> new Pool(p.getName(), p.getType() == MemoryType.HEAP))
                .toList();
    }

    public static List<String> poolNames() {
        return ManagementFactory.getMemoryPoolMXBeans().stream().map(MemoryPoolMXBean::getName).toList();
    }

    /** El máximo del heap que la JVM usará: {@code -Xmx}, o el porcentaje de la RAM (o del límite del contenedor). */
    public static long maxHeapBytes() {
        return Runtime.getRuntime().maxMemory();
    }

    /** El GC que eligió la ergonomía (o la flag): el nombre de sus recolectores. */
    public static List<String> garbageCollectors() {
        return ManagementFactory.getGarbageCollectorMXBeans().stream().map(b -> b.getName()).toList();
    }

    /** Memoria en vuelo de una carga (ley de Little): peticiones por segundo × segundos por petición × bytes por petición. */
    public static long inFlightBytes(double requestsPerSecond, double secondsPerRequest, long bytesPerRequest) {
        return (long) Math.ceil(requestsPerSecond * secondsPerRequest) * bytesPerRequest;
    }
}
