package dev.raul.oskar.learning.java.victims;

import java.util.concurrent.CountDownLatch;

/**
 * Víctima "lenta, parece colgada y la CPU baja": dos transferencias toman las mismas dos cuentas en orden opuesto.
 * {@code jcmd <pid> Thread.print} termina con "Found one Java-level deadlock" y los nombres de los dos hilos.
 */
public final class Deadlock {

    private static final Object ACCOUNT_A = new Object();
    private static final Object ACCOUNT_B = new Object();

    private Deadlock() {
    }

    public static void main(String[] args) throws InterruptedException {
        CountDownLatch bothHoldOne = new CountDownLatch(2);
        Thread ab = new Thread(() -> transfer(ACCOUNT_A, ACCOUNT_B, bothHoldOne), "transfer-A-to-B");
        Thread ba = new Thread(() -> transfer(ACCOUNT_B, ACCOUNT_A, bothHoldOne), "transfer-B-to-A");
        ab.start();
        ba.start();
        bothHoldOne.await();
        Victim.ready("deadlock");
        Victim.parkForever();
    }

    private static void transfer(Object from, Object to, CountDownLatch bothHoldOne) {
        synchronized (from) {
            bothHoldOne.countDown();
            try {
                bothHoldOne.await(); // el otro hilo ya tiene su primera cuenta: el deadlock es seguro
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            synchronized (to) {
                System.out.println("nunca llega aquí");
            }
        }
    }
}
