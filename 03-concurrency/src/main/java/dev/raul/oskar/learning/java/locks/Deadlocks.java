package dev.raul.oskar.learning.java.locks;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Deadlock con dos cuentas de la tienda (por ejemplo, saldo del cliente y saldo a favor): transferir de A a B toma
 * A y luego B; de B a A, al revés. Con dos hilos en sentidos opuestos se cumplen las cuatro condiciones de Coffman
 * (exclusión mutua, retener y esperar, sin expropiación, espera circular). Y dos arreglos.
 */
public final class Deadlocks {

    private Deadlocks() {
    }

    public static final class Account {
        final long id;
        final ReentrantLock lock = new ReentrantLock();
        long balanceCents;

        public Account(long id, long balanceCents) {
            this.id = id;
            this.balanceCents = balanceCents;
        }

        public long balanceCents() {
            lock.lock();
            try {
                return balanceCents;
            } finally {
                lock.unlock();
            }
        }
    }

    /** El orden de los locks depende de los argumentos: dos transferencias opuestas se interbloquean. */
    public static void transferNaive(Account from, Account to, long cents) throws InterruptedException {
        from.lock.lockInterruptibly(); // interrumpible, para poder deshacer el deadlock en las pruebas
        try {
            pause();
            to.lock.lockInterruptibly();
            try {
                move(from, to, cents);
            } finally {
                to.lock.unlock();
            }
        } finally {
            from.lock.unlock();
        }
    }

    /** Arreglo 1: orden global por id; siempre se toma primero la cuenta de id menor. Rompe la espera circular. */
    public static void transferOrdered(Account from, Account to, long cents) throws InterruptedException {
        Account first = from.id < to.id ? from : to;
        Account second = first == from ? to : from;
        first.lock.lockInterruptibly();
        try {
            pause();
            second.lock.lockInterruptibly();
            try {
                move(from, to, cents);
            } finally {
                second.lock.unlock();
            }
        } finally {
            first.lock.unlock();
        }
    }

    /** Arreglo 2: {@code tryLock} con plazo y espera aleatoria; rompe "retener y esperar" (cuidado con el livelock). */
    public static boolean transferWithTryLock(Account from, Account to, long cents, int attempts) throws InterruptedException {
        for (int i = 0; i < attempts; i++) {
            if (from.lock.tryLock(10, TimeUnit.MILLISECONDS)) {
                try {
                    if (to.lock.tryLock(10, TimeUnit.MILLISECONDS)) {
                        try {
                            move(from, to, cents);
                            return true;
                        } finally {
                            to.lock.unlock();
                        }
                    }
                } finally {
                    from.lock.unlock();
                }
            }
            Thread.sleep(ThreadLocalRandom.current().nextInt(1, 5)); // backoff aleatorio: evita el livelock
        }
        return false;
    }

    private static void move(Account from, Account to, long cents) {
        if (from.balanceCents < cents) {
            throw new IllegalStateException("saldo insuficiente en " + from.id);
        }
        from.balanceCents -= cents;
        to.balanceCents += cents;
    }

    private static void pause() throws InterruptedException {
        Thread.sleep(20); // agranda la ventana para que el deadlock ocurra de forma reproducible
    }
}
