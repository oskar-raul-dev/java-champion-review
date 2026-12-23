package dev.raul.oskar.learning.java.locks;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Una cola acotada de pedidos por despachar, en dos versiones: {@code wait}/{@code notifyAll} sobre el monitor y
 * {@code ReentrantLock} con dos {@code Condition}. En las dos, la espera va en un {@code while}: un hilo puede
 * despertar sin motivo (despertar espurio) o encontrar que otro se le adelantó entre el aviso y la readquisición.
 */
public final class BoundedBuffer {

    private BoundedBuffer() {
    }

    public static final class MonitorBuffer<T> {
        private final Deque<T> items = new ArrayDeque<>();
        private final int capacity;

        public MonitorBuffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void put(T item) throws InterruptedException {
            while (items.size() == capacity) { // while, nunca if
                wait();
            }
            items.addLast(item);
            notifyAll(); // notify a secas podría despertar a otro productor y dejar dormidos a los consumidores
        }

        public synchronized T take() throws InterruptedException {
            while (items.isEmpty()) {
                wait();
            }
            T item = items.removeFirst();
            notifyAll();
            return item;
        }
    }

    /** Dos condiciones separan a quien espera espacio de quien espera elementos: se despierta solo a quien sirve. */
    public static final class ConditionBuffer<T> {
        private final Deque<T> items = new ArrayDeque<>();
        private final int capacity;
        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notFull = lock.newCondition();
        private final Condition notEmpty = lock.newCondition();

        public ConditionBuffer(int capacity) {
            this.capacity = capacity;
        }

        public void put(T item) throws InterruptedException {
            lock.lockInterruptibly();
            try {
                while (items.size() == capacity) {
                    notFull.await();
                }
                items.addLast(item);
                notEmpty.signal();
            } finally {
                lock.unlock();
            }
        }

        public T take() throws InterruptedException {
            lock.lockInterruptibly();
            try {
                while (items.isEmpty()) {
                    notEmpty.await();
                }
                T item = items.removeFirst();
                notFull.signal();
                return item;
            } finally {
                lock.unlock();
            }
        }
    }
}
