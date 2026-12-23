package dev.raul.oskar.learning.java.ffm;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Llamar a la biblioteca de C sin JNI: el {@link Linker} busca un símbolo ({@code strlen}, {@code qsort}), se describe
 * su firma con un {@link FunctionDescriptor} y se obtiene un {@code MethodHandle} (<em>downcall</em>). Para que C llame
 * a Java (el comparador de {@code qsort}) se crea un <em>upcall stub</em>: un puntero a función que entra a un método
 * de Java. Esos métodos son <em>restringidos</em>: javac avisa al compilar (se suprime aquí, a propósito) y la JVM al
 * correr, salvo con {@code --enable-native-access}.
 */
@SuppressWarnings("restricted")
public final class Libc {

    private static final Linker LINKER = Linker.nativeLinker();

    /** {@code size_t strlen(const char *s)}. */
    private static final MethodHandle STRLEN = LINKER.downcallHandle(
            LINKER.defaultLookup().find("strlen").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));

    /** {@code void qsort(void *base, size_t n, size_t size, int (*cmp)(const void *, const void *))}. */
    private static final MethodHandle QSORT = LINKER.downcallHandle(
            LINKER.defaultLookup().find("qsort").orElseThrow(),
            FunctionDescriptor.ofVoid(ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.ADDRESS));

    private Libc() {
    }

    public static long strlen(String text) throws Throwable {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment cString = arena.allocateFrom(text); // copia a UTF-8 con su '\0' final
            return (long) STRLEN.invokeExact(cString);
        }
    }

    /** El comparador que C llama por cada par: recibe direcciones y lee los enteros de ahí. */
    static int compareInts(MemorySegment a, MemorySegment b) {
        int x = a.reinterpret(4).get(ValueLayout.JAVA_INT, 0);
        int y = b.reinterpret(4).get(ValueLayout.JAVA_INT, 0);
        return Integer.compare(x, y);
    }

    public static int[] qsort(int... values) throws Throwable {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment array = arena.allocateFrom(ValueLayout.JAVA_INT, values);
            MethodHandle compare = MethodHandles.lookup().findStatic(Libc.class, "compareInts",
                    MethodType.methodType(int.class, MemorySegment.class, MemorySegment.class));
            MemorySegment comparator = LINKER.upcallStub(compare,
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS), arena);
            QSORT.invokeExact(array, (long) values.length, ValueLayout.JAVA_INT.byteSize(), comparator);
            return array.toArray(ValueLayout.JAVA_INT);
        }
    }
}
