package dev.raul.oskar.learning.java.gc;

import java.util.ArrayList;
import java.util.List;

/**
 * Los recolectores de HotSpot y en qué versiones existen. Las versiones salen de los JEP: CMS deprecado en 9
 * (JEP 291) y removido en 14 (JEP 363); G1 por defecto en 9 (JEP 248); ZGC experimental en 11 (JEP 333) y de
 * producción en 15 (JEP 377); Shenandoah experimental en 12 (JEP 189) y de producción en 15 (JEP 379); Epsilon
 * experimental desde 11 (JEP 318) y para siempre.
 */
public enum GcKind {

    SERIAL("-XX:+UseSerialGC", 1, 1, 0, "Un hilo, stop-the-world; heaps chicos y contenedores de 1 CPU"),
    PARALLEL("-XX:+UseParallelGC", 1, 1, 0, "Varios hilos, stop-the-world; máximo throughput; por defecto en 8"),
    CMS("-XX:+UseConcMarkSweepGC", 1, 1, 14, "Marcado concurrente sin compactar: fragmentación y concurrent mode failure"),
    G1("-XX:+UseG1GC", 7, 7, 0, "Regiones, pausas objetivo (MaxGCPauseMillis); por defecto desde 9"),
    ZGC("-XX:+UseZGC", 11, 15, 0, "Concurrente, pausas sub-milisegundo; generacional opcional en 21, por defecto en 23"),
    SHENANDOAH("-XX:+UseShenandoahGC", 12, 15, 0, "Concurrente con compactación concurrente; no viene en las builds de Oracle"),
    EPSILON("-XX:+UseEpsilonGC", 11, Integer.MAX_VALUE, 0, "No recolecta: asigna hasta el OutOfMemoryError; para medir y probar");

    private final String flag;
    private final int experimentalSince;
    private final int productSince;
    private final int removedIn;
    private final String summary;

    GcKind(String flag, int experimentalSince, int productSince, int removedIn, String summary) {
        this.flag = flag;
        this.experimentalSince = experimentalSince;
        this.productSince = productSince;
        this.removedIn = removedIn;
        this.summary = summary;
    }

    public String flag() {
        return flag;
    }

    public String summary() {
        return summary;
    }

    /** Si la versión mayor dada lo trae (como experimental o de producción). */
    public boolean availableIn(int feature) {
        return feature >= experimentalSince && (removedIn == 0 || feature < removedIn);
    }

    /** Si en esa versión hay que desbloquearlo con {@code -XX:+UnlockExperimentalVMOptions}. */
    public boolean experimentalIn(int feature) {
        return availableIn(feature) && feature < productSince;
    }

    /** Los flags para activarlo en esa versión, con el desbloqueo antes si hace falta (el orden importa). */
    public List<String> flags(int feature) {
        if (!availableIn(feature)) {
            throw new IllegalArgumentException(this + " no existe en Java " + feature);
        }
        List<String> flags = new ArrayList<>();
        if (experimentalIn(feature)) {
            flags.add("-XX:+UnlockExperimentalVMOptions");
        }
        flags.add(flag);
        return flags;
    }

    /**
     * El recolector que la JVM elige sola (ergonomía): una máquina con menos de 2 CPUs o menos de 1,792 MB no es
     * "de clase servidor" y recibe Serial; si lo es, Parallel hasta 8 y G1 desde 9.
     */
    public static GcKind defaultFor(int feature, int cpus, long memoryBytes) {
        boolean serverClass = cpus >= 2 && memoryBytes >= 1_792L * 1024 * 1024;
        if (!serverClass) {
            return SERIAL;
        }
        return feature >= 9 ? G1 : PARALLEL;
    }
}
