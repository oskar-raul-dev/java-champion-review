package dev.raul.oskar.learning.java.concurrencyproblems;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Los filósofos comensales: N filósofos, N tenedores, cada uno necesita los dos que tiene al lado. Si todos toman el
 * izquierdo a la vez, deadlock. Dos arreglos: orden global (el último toma primero el derecho) y un portero
 * ({@code Semaphore(N-1)}) que nunca deja sentarse a todos.
 */
public final class DiningPhilosophers {

    public enum Strategy { ORDERED, WAITER }

    private final ReentrantLock[] forks;
    private final Semaphore waiter;
    private final Strategy strategy;
    private final AtomicIntegerArray meals;

    public DiningPhilosophers(int n, Strategy strategy) {
        forks = new ReentrantLock[n];
        for (int i = 0; i < n; i++) {
            forks[i] = new ReentrantLock();
        }
        waiter = new Semaphore(n - 1);
        this.strategy = strategy;
        meals = new AtomicIntegerArray(n);
    }

    public void eat(int philosopher) throws InterruptedException {
        int left = philosopher;
        int right = (philosopher + 1) % forks.length;
        int first = left;
        int second = right;
        if (strategy == Strategy.ORDERED && first > second) { // rompe la espera circular
            first = right;
            second = left;
        }
        if (strategy == Strategy.WAITER) {
            waiter.acquire();
        }
        try {
            forks[first].lockInterruptibly();
            try {
                forks[second].lockInterruptibly();
                try {
                    meals.incrementAndGet(philosopher);
                } finally {
                    forks[second].unlock();
                }
            } finally {
                forks[first].unlock();
            }
        } finally {
            if (strategy == Strategy.WAITER) {
                waiter.release();
            }
        }
    }

    public int meals(int philosopher) {
        return meals.get(philosopher);
    }
}
