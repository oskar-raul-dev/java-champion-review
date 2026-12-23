package dev.raul.oskar.learning.java.immutability;

/**
 * Clases <em>value-based</em> ({@code Integer}, {@code Optional}, {@code LocalDate}…): su identidad no importa y puede
 * compartirse o cambiar entre versiones. Por eso {@code ==} sobre ellas no es fiable y sincronizar sobre ellas es un
 * error: dos partes del código que no se conocen pueden estar bloqueando el mismo {@code Integer} del caché. Desde 16,
 * {@code javac} avisa ({@code [synchronization]}) y la JVM lo diagnostica con
 * {@code -XX:+UnlockDiagnosticVMOptions -XX:DiagnoseSyncOnValueBasedClasses=1} (lanza) o {@code =2} (registra). Con Valhalla (posterior a 25) serán clases de valor sin identidad y
 * sincronizar sobre ellas fallará siempre.
 */
public final class ValueBased {

    private ValueBased() {
    }

    /** Dos "locks" distintos que resultan ser el mismo objeto por el caché de {@code Integer}. */
    public static boolean sameLock(int a, int b) {
        Integer first = a;
        Integer second = b;
        return first == second;
    }

    /** Sincronizar sobre un {@code Integer}: compila con aviso (aquí suprimido a propósito) y es un error de diseño. */
    @SuppressWarnings("synchronization")
    public static int lockedIncrement(Integer lock, int[] counter) {
        synchronized (lock) {
            return ++counter[0];
        }
    }
}
