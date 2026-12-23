package dev.raul.oskar.learning.java.basics;

/**
 * Enteros: overflow silencioso, aritmética exacta, división con negativos, desplazamientos y bits.
 */
public final class Integers {

    private Integers() {
    }

    /** {@code int} se desborda sin avisar: {@code Integer.MAX_VALUE + 1} es {@code Integer.MIN_VALUE}. */
    public static int silentOverflow(int a, int b) {
        return a + b;
    }

    /** {@code Math.addExact} [8] lanza {@code ArithmeticException} en lugar de desbordarse. */
    public static int exactSum(int a, int b) {
        return Math.addExact(a, b);
    }

    /** {@code Math.abs(Integer.MIN_VALUE)} sigue siendo negativo: no hay {@code int} positivo para 2³¹. */
    public static int abs(int x) {
        return Math.abs(x);
    }

    /** {@code (long) x * y} convierte antes de multiplicar; {@code (long) (x * y)} convierte el resultado ya desbordado. */
    public static long[] widenBeforeAndAfter(int x, int y) {
        return new long[] {(long) x * y, (long) (x * y)};
    }

    /** {@code %} conserva el signo del dividendo; {@code Math.floorMod} [8] da siempre un resultado con el signo del divisor. */
    public static int[] remainderAndFloorMod(int a, int b) {
        return new int[] {a % b, Math.floorMod(a, b)};
    }

    /** {@code >>} copia el bit de signo; {@code >>>} mete ceros. */
    public static int[] shifts(int x, int n) {
        return new int[] {x >> n, x >>> n};
    }

    /** Un {@code int} leído como sin signo: {@code & 0xFFFFFFFFL} o {@code Integer.toUnsignedLong} [8]. */
    public static long unsigned(int x) {
        return x & 0xFFFFFFFFL;
    }

    /** Cuántos bits encendidos y cuántos ceros a la izquierda: base de muchos trucos de bits. */
    public static int[] bits(int x) {
        return new int[] {Integer.bitCount(x), Integer.numberOfLeadingZeros(x)};
    }

    /**
     * El operador compuesto oculta un cast: {@code s += 100_000} compila con un {@code short} y lo trunca, mientras
     * que {@code s = s + 100_000} no compila. Desde Java 20, {@code -Xlint:lossy-conversions} lo avisa; aquí se
     * suprime porque el aviso es justo lo que se demuestra.
     */
    @SuppressWarnings("lossy-conversions")
    public static short compoundAssignment(short s, int delta) {
        s += delta;
        return s;
    }
}
