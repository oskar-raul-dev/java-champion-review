package dev.raul.oskar.learning.java.memory;

import java.util.ArrayList;
import java.util.List;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;

/**
 * Cuánto pesa un objeto, medido con JOL (Java Object Layout): un encabezado (mark word de 8 bytes más el puntero a
 * la clase, 4 bytes con <em>compressed class pointers</em>), los campos (reordenados por la JVM para no desperdiciar)
 * y relleno hasta múltiplo de 8.
 */
public final class ObjectSizes {

    static {
        // JOL no puede pedir el offset de los campos de un record con Unsafe; este modo lo calcula de otra forma.
        System.setProperty("jol.magicFieldOffset", "true");
    }

    private ObjectSizes() {
    }

    /** Sin campos: solo el encabezado (12 bytes) más relleno hasta 16. */
    public static final class Empty {
    }

    /** Un {@code byte} cabe en el hueco del encabezado: sigue en 16. */
    public static final class OneByte {
        byte value;
    }

    /** Un precio como lo guardaría la tienda: un {@code long} de centavos y una referencia a la moneda. */
    public static final class Price {
        long cents;
        String currency;
    }

    /** El tamaño superficial de una instancia de la clase (sin seguir referencias). */
    public static long shallowSize(Class<?> type) {
        return ClassLayout.parseClass(type).instanceSize();
    }

    /** El tamaño profundo: el objeto y todo lo que alcanza. */
    public static long deepSize(Object root) {
        return GraphLayout.parseInstance(root).totalSize();
    }

    /** El layout legible: offsets, tamaños, encabezado y relleno. */
    public static String layout(Object instance) {
        return ClassLayout.parseInstance(instance).toPrintable();
    }

    /** Mil números como {@code ArrayList<Integer>} (un objeto por número) frente a un {@code int[]}. */
    public static long[] boxedListVersusPrimitiveArray(int n) {
        List<Integer> boxed = new ArrayList<>(n);
        int[] primitive = new int[n];
        for (int i = 0; i < n; i++) {
            boxed.add(1_000 + i); // fuera de la caché de Integer: un objeto nuevo por elemento
            primitive[i] = 1_000 + i;
        }
        return new long[] {deepSize(boxed), deepSize(primitive)};
    }
}
