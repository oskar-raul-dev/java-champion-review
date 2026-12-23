package dev.raul.oskar.learning.java.victims;

/**
 * Víctima "lenta y CPU baja, pero no colgada": 50 hilos pasan por un mismo {@code synchronized} que hace una llamada
 * lenta adentro. Un thread dump muestra uno en {@code TIMED_WAITING} con el lock y casi todos los demás en
 * {@code BLOCKED (on object monitor)} esperando el mismo objeto. Dos dumps espaciados muestran que el dueño cambia
 * (contención) en lugar de quedarse igual para siempre (deadlock).
 */
public final class Contention {

    private static final Object INVENTORY = new Object();

    private Contention() {
    }

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 50; i++) {
            Thread worker = new Thread(Contention::work, "order-worker-" + i);
            worker.setDaemon(true);
            worker.start();
        }
        Victim.ready("contention");
        Victim.parkForever();
    }

    private static void work() {
        while (true) {
            synchronized (INVENTORY) {
                try {
                    Thread.sleep(50); // la "consulta al inventario", con el lock tomado
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}
