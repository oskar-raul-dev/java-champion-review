package dev.raul.oskar.learning.java.collections;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Iteradores fail-fast: modificar una lista mientras se recorre con for-each lanza
 * {@code ConcurrentModificationException}… casi siempre. Es un mecanismo de "mejor esfuerzo" ({@code modCount}), no
 * una garantía.
 */
public final class FailFast {

    private FailFast() {
    }

    /** Quita con {@code list.remove} dentro de un for-each: el iterador detecta el cambio en el siguiente {@code next}. */
    public static List<String> removeInsideForEach(List<String> source, String toRemove) {
        List<String> list = new ArrayList<>(source);
        for (String s : list) {
            if (s.equals(toRemove)) {
                list.remove(s);
            }
        }
        return list;
    }

    /** La forma correcta con el iterador. */
    public static List<String> removeWithIterator(List<String> source, Predicate<String> condition) {
        List<String> list = new ArrayList<>(source);
        for (Iterator<String> it = list.iterator(); it.hasNext();) {
            if (condition.test(it.next())) {
                it.remove();
            }
        }
        return list;
    }

    /** La forma moderna [8]: {@code removeIf}, en una sola pasada. */
    public static List<String> removeIf(List<String> source, Predicate<String> condition) {
        List<String> list = new ArrayList<>(source);
        list.removeIf(condition);
        return list;
    }
}
