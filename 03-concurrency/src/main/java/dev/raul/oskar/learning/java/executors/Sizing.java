package dev.raul.oskar.learning.java.executors;

/**
 * Cómo dimensionar un pool, con números y no a ojo.
 */
public final class Sizing {

    private Sizing() {
    }

    /** Ley de Little: tareas en vuelo = tasa de llegada × tiempo en el sistema. */
    public static long littlesLaw(double arrivalsPerSecond, double secondsInSystem) {
        return (long) Math.ceil(arrivalsPerSecond * secondsInSystem);
    }

    /**
     * Para trabajo de E/S: núcleos × (1 + espera / cálculo), con tope en lo que aguanta el destino (la base, la
     * pasarela). Para trabajo de CPU, la espera es casi cero y queda en el número de núcleos.
     */
    public static int ioBoundPoolSize(int cores, double waitMillis, double computeMillis, int downstreamLimit) {
        int ideal = (int) Math.ceil(cores * (1 + waitMillis / computeMillis));
        return Math.min(ideal, downstreamLimit);
    }

    /** Los núcleos que ve la JVM: en un contenedor respeta el límite de CPU, y se fuerza con {@code -XX:ActiveProcessorCount}. */
    public static int availableCores() {
        return Runtime.getRuntime().availableProcessors();
    }
}
