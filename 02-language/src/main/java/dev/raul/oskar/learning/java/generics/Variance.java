package dev.raul.oskar.learning.java.generics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Varianza. Los arreglos son <em>covariantes</em> ({@code String[]} es un {@code Object[]}) y fallan en runtime con
 * {@link ArrayStoreException}; los genéricos son <em>invariantes</em> ({@code List<String>} no es una
 * {@code List<Object>}) y fallan al compilar. Los comodines devuelven la flexibilidad: <b>PECS</b>,
 * <em>Producer Extends, Consumer Super</em> (EJ-31).
 */
public final class Variance {

    private Variance() {
    }

    /** Compila y falla en runtime: el arreglo recuerda que es de {@code String}. */
    public static void storeIntegerInStringArray() {
        Object[] objects = new String[1];
        objects[0] = 42; // ArrayStoreException
    }

    /** Productor: de {@code src} solo se lee, así que acepta cualquier subtipo de {@code Number}. */
    public static double sum(Collection<? extends Number> src) {
        double total = 0;
        for (Number n : src) {
            total += n.doubleValue();
        }
        return total;
    }

    /** Consumidor: en {@code dst} solo se escribe, así que acepta {@code Integer} o cualquier supertipo. */
    public static void addDefaults(List<? super Integer> dst) {
        dst.add(1);
        dst.add(10);
    }

    /** Las dos cosas: la firma de {@code Collections.copy}. */
    public static <T> void copy(List<? super T> dst, List<? extends T> src) {
        dst.addAll(src);
    }

    /**
     * Captura de comodín: con {@code List<?>} no se puede escribir (no se sabe el tipo), pero un método auxiliar
     * genérico "captura" el tipo desconocido con un nombre y permite intercambiar elementos.
     */
    public static void swap(List<?> list, int i, int j) {
        swapCaptured(list, i, j);
    }

    private static <E> void swapCaptured(List<E> list, int i, int j) {
        E tmp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, tmp);
    }

    /** Lo que se pierde con un comodín sin cota: solo se puede leer como {@code Object} (y agregar {@code null}). */
    public static List<Object> readAll(List<?> unknown) {
        return new ArrayList<>(unknown);
    }
}
