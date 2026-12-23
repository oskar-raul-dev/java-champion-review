package dev.raul.oskar.learning.java.concurrentcollections;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * La función de {@code computeIfAbsent} corre con el bin bloqueado. Dos reglas: nada lento adentro (E/S, una llamada
 * remota: bloquea a todos los que caen en el mismo bin) y nunca modificar el mismo mapa desde la función. Un memo
 * recursivo (Fibonacci con caché) hace justo eso: {@code ConcurrentHashMap} lanza
 * {@code IllegalStateException("Recursive update")} y {@code HashMap}, {@code ConcurrentModificationException}
 * (las dos desde 9; en 8 la recursión podía colgarse para siempre).
 */
public final class ComputeTraps {

    private ComputeTraps() {
    }

    /** Memo recursivo: modifica el mapa dentro de su propia función. */
    public static BigInteger fibonacciMemo(Map<Integer, BigInteger> memo, int n) {
        if (n < 2) {
            return BigInteger.valueOf(n);
        }
        return memo.computeIfAbsent(n, k -> fibonacciMemo(memo, k - 1).add(fibonacciMemo(memo, k - 2)));
    }

    /** El arreglo: calcular afuera y luego guardar (con {@code putIfAbsent}, la carrera es benigna: mismo valor). */
    public static BigInteger fibonacciSafe(Map<Integer, BigInteger> memo, int n) {
        if (n < 2) {
            return BigInteger.valueOf(n);
        }
        BigInteger cached = memo.get(n);
        if (cached != null) {
            return cached;
        }
        BigInteger value = fibonacciSafe(memo, n - 1).add(fibonacciSafe(memo, n - 2));
        memo.putIfAbsent(n, value);
        return value;
    }

    public static Map<Integer, BigInteger> concurrentMemo() {
        return new ConcurrentHashMap<>();
    }

    public static Map<Integer, BigInteger> plainMemo() {
        return new HashMap<>();
    }
}
