package dev.raul.oskar.learning.java.collections;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Las cuentas de {@code java.util.HashMap}, replicadas para poder probarlas sin abrir sus campos privados: el hash
 * perturbado, el índice del cubo, el tamaño de la tabla y el umbral de resize. Y cómo fabricar colisiones.
 */
public final class HashMapInternals {

    /** Una lista de cubo se convierte en árbol rojinegro al llegar a 8 nodos [8]… */
    public static final int TREEIFY_THRESHOLD = 8;
    /** …si la tabla tiene al menos 64 cubos; si no, se duplica la tabla en lugar de hacer el árbol. */
    public static final int MIN_TREEIFY_CAPACITY = 64;
    public static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private HashMapInternals() {
    }

    /**
     * {@code HashMap.hash}: mezcla los 16 bits altos con los bajos, porque el índice solo usa los bits bajos y muchos
     * {@code hashCode} (como los de {@code Float} o enteros pequeños desplazados) varían solo en los altos.
     */
    public static int spread(Object key) {
        int h;
        return key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }

    /** El cubo: {@code (n - 1) & hash}, que equivale a {@code hash % n} porque {@code n} es potencia de dos. */
    public static int bucketIndex(Object key, int tableSize) {
        if (Integer.bitCount(tableSize) != 1) {
            throw new IllegalArgumentException("el tamaño de la tabla es potencia de dos: " + tableSize);
        }
        return (tableSize - 1) & spread(key);
    }

    /** La siguiente potencia de dos, como {@code HashMap.tableSizeFor}. */
    public static int tableSizeFor(int capacity) {
        int n = -1 >>> Integer.numberOfLeadingZeros(Math.max(1, capacity) - 1);
        return n < 0 ? 1 : n + 1;
    }

    /** Con cuántos elementos se duplica una tabla de {@code tableSize} cubos. */
    public static int resizeThreshold(int tableSize) {
        return (int) (tableSize * DEFAULT_LOAD_FACTOR);
    }

    /**
     * Cuántos cubos hacen falta para {@code expected} elementos sin resize: el error clásico es
     * {@code new HashMap<>(expected)}, que se queda corto por el factor de carga. {@code HashMap.newHashMap} [19]
     * hace esta cuenta.
     */
    public static int tableSizeForExpected(int expected) {
        return tableSizeFor((int) Math.ceil(expected / DEFAULT_LOAD_FACTOR));
    }

    /** Un {@code HashMap} dimensionado para {@code expected} elementos sin resize [19]. */
    public static <K, V> Map<K, V> presized(int expected) {
        return HashMap.newHashMap(expected);
    }

    /**
     * {@code "Aa"} y {@code "BB"} tienen el mismo {@code hashCode} (2112), y por cómo se calcula el de {@code String},
     * cualquier concatenación de {@code k} bloques de esos dos también colisiona: 2^k cadenas con un solo hash. Es la
     * base de los ataques de colisión que motivaron el treeify de Java 8.
     */
    public static List<String> collidingStrings(int blocks) {
        List<String> result = new ArrayList<>(List.of(""));
        for (int i = 0; i < blocks; i++) {
            List<String> next = new ArrayList<>(result.size() * 2);
            for (String prefix : result) {
                next.add(prefix + "Aa");
                next.add(prefix + "BB");
            }
            result = next;
        }
        return result;
    }

    /** Una llave cuyo {@code hashCode} es siempre el mismo; si es {@code Comparable}, el árbol del cubo la ordena. */
    public record BadKey(int id) implements Comparable<BadKey> {
        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public int compareTo(BadKey other) {
            return Integer.compare(id, other.id);
        }
    }
}
