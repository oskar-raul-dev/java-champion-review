package dev.raul.oskar.learning.java.livecoding;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Recursión profunda: con la pila por defecto (~512 KB a 1 MB), una recursión de un millón de niveles lanza
 * {@link StackOverflowError}. Dos salidas: un hilo con pila grande ({@code new Thread(null, r, n, 1 << 26)}, el
 * truco de las plataformas de competencia) o convertir la recursión en un bucle con una pila explícita.
 */
public final class DeepRecursion {

    private DeepRecursion() {
    }

    /** La profundidad de una "lista enlazada" de n nodos, recursiva. */
    static long depthRecursive(long remaining) {
        return remaining == 0 ? 0 : 1 + depthRecursive(remaining - 1);
    }

    /** Lo mismo en un hilo con una pila del tamaño pedido. */
    public static long depthOnBigStack(long n, long stackBytes) throws InterruptedException {
        AtomicLong result = new AtomicLong(-1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread worker = new Thread(null, () -> {
            try {
                result.set(depthRecursive(n));
            } catch (StackOverflowError e) {
                failure.set(e);
            }
        }, "deep", stackBytes);
        worker.start();
        worker.join();
        if (failure.get() != null) {
            throw (StackOverflowError) failure.get();
        }
        return result.get();
    }

    /** Sin recursión: la pila vive en el heap (un {@link ArrayDeque}) y crece hasta donde haya memoria. */
    public static long depthIterative(long n) {
        Deque<Long> stack = new ArrayDeque<>();
        for (long i = n; i > 0; i--) {
            stack.push(i);
        }
        long depth = 0;
        while (!stack.isEmpty()) {
            stack.pop();
            depth++;
        }
        return depth;
    }
}
