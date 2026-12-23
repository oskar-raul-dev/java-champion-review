package dev.raul.oskar.learning.java.ffm;

import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;

/**
 * Memoria fuera del heap con la FFM API [22]: un {@link Arena} decide cuánto vive la memoria (y la libera toda junta al
 * cerrarse), un {@link MemorySegment} es un trozo con límites y dueño, y un {@link MemoryLayout} describe su forma
 * (como un {@code struct} de C). Todo con comprobaciones: nada de direcciones sueltas como en {@code Unsafe}.
 */
public final class OffHeap {

    /** {@code struct point { int x; int y; }}: dos enteros de 4 bytes. */
    public static final StructLayout POINT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withName("x"),
            ValueLayout.JAVA_INT.withName("y"));

    public static final VarHandle X = POINT.varHandle(MemoryLayout.PathElement.groupElement("x"));
    public static final VarHandle Y = POINT.varHandle(MemoryLayout.PathElement.groupElement("y"));

    private OffHeap() {
    }

    /** Suma enteros guardados fuera del heap, en memoria que se libera al salir del try. */
    public static long sum(int... values) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment segment = arena.allocate(ValueLayout.JAVA_INT, values.length);
            for (int i = 0; i < values.length; i++) {
                segment.setAtIndex(ValueLayout.JAVA_INT, i, values[i]);
            }
            long total = 0;
            for (int i = 0; i < values.length; i++) {
                total += segment.getAtIndex(ValueLayout.JAVA_INT, i);
            }
            return total;
        } // aquí se libera la memoria nativa, sin esperar al GC
    }

    /** Escribe y lee un {@code struct point} por nombre de campo. */
    public static String point(int x, int y) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment p = arena.allocate(POINT);
            X.set(p, 0L, x);
            Y.set(p, 0L, y);
            return "(" + (int) X.get(p, 0L) + ", " + (int) Y.get(p, 0L) + ")";
        }
    }
}
