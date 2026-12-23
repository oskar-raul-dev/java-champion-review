package dev.raul.oskar.learning.java.victims;

/**
 * Víctima "CPU al 100 %": un hilo, {@code price-recalc}, recalcula precios en un bucle sin pausa; los demás duermen.
 * En Linux, {@code top -H -p <pid>} da el hilo del sistema (en decimal) y {@code jstack} lo muestra como
 * {@code nid=0x…} (en hexadecimal). En cualquier sistema, dos {@code jcmd <pid> Thread.print} seguidos muestran cuál
 * aumentó su {@code cpu=}.
 */
public final class CpuHog {

    private static volatile long sink;

    private CpuHog() {
    }

    public static void main(String[] args) throws InterruptedException {
        Thread hog = new Thread(CpuHog::recalculate, "price-recalc");
        hog.setDaemon(true);
        hog.start();
        for (int i = 0; i < 3; i++) {
            Thread idle = new Thread(CpuHog::sleepForever, "idle-" + i);
            idle.setDaemon(true);
            idle.start();
        }
        Victim.ready("cpuhog");
        Victim.parkForever();
    }

    private static void recalculate() {
        long price = 1;
        while (true) {
            price = price * 31 + 7; // trabajo puro de CPU, sin E/S ni esperas
            sink = price;
        }
    }

    private static void sleepForever() {
        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
