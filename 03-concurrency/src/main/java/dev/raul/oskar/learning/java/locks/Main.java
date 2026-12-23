package dev.raul.oskar.learning.java.locks;

import dev.raul.oskar.learning.java.jmm.ConcurrencyHarness;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Recorrido corto de la lección {@code locks}. Los casos completos están en {@code LocksTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== Reservas sin sobreventa: 64 hilos piden 1 unidad de 50 ==");
        var stock = new StockReservations.SynchronizedStock(Map.of("ELE-0042", 50));
        AtomicInteger granted = new AtomicInteger();
        ConcurrencyHarness.runConcurrently(64, Duration.ofSeconds(10), () -> {
            if (stock.reserve("ELE-0042", 1)) {
                granted.incrementAndGet();
            }
        });
        System.out.println("concedidas " + granted + ", quedan " + stock.available("ELE-0042"));

        System.out.println("== ReadWriteLock ==");
        System.out.println("subir de lectura a escritura: " + ReadWriteTraps.upgradeReadToWrite(100));
        System.out.println("bajar de escritura a lectura: " + ReadWriteTraps.downgradeWriteToRead());

        System.out.println("== CAS ==");
        System.out.println("ABA con AtomicReference pasa: " + CasTraps.abaGoesUnnoticed());
        System.out.println("ABA con AtomicStampedReference pasa: " + CasTraps.stampedReferenceDetectsAba());

        System.out.println("== Sincronizadores ==");
        System.out.println("Semaphore(1) tras release sin acquire: " + Synchronizers.permitsAfterReleaseWithoutAcquire(1));
    }
}
