package dev.raul.oskar.learning.java.generics;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Erasure: los genéricos existen para el compilador. En runtime, {@code List<String>} y {@code List<Integer>} son la
 * misma clase {@code ArrayList}; lo que sobrevive es la <em>firma</em> de campos, métodos y superclases (el atributo
 * {@code Signature} del {@code .class}), que la reflexión puede leer. Y para que el polimorfismo funcione tras borrar
 * los tipos, javac genera <em>bridge methods</em>.
 */
public final class Erasure {

    /** Un campo con tipo genérico: el tipo completo queda en la firma y se lee con reflexión. */
    public Map<String, List<Integer>> stockBySku;

    /** Implementa {@code Comparator<String>}: javac agrega un {@code compare(Object, Object)} puente que hace el cast. */
    public static final class SkuComparator implements Comparator<String> {
        @Override
        public int compare(String a, String b) {
            return a.compareToIgnoreCase(b);
        }
    }

    private Erasure() {
    }

    public static boolean sameRuntimeClass(List<String> a, List<Integer> b) {
        return a.getClass() == b.getClass();
    }

    public static String genericTypeOfField() throws NoSuchFieldException {
        Field f = Erasure.class.getField("stockBySku");
        Type t = f.getGenericType();
        return t.getTypeName();
    }

    /** Los métodos {@code compare} de {@link SkuComparator}: el que escribiste y el puente que agregó javac. */
    public static List<String> compareMethods() {
        return Arrays.stream(SkuComparator.class.getDeclaredMethods())
                .filter(m -> m.getName().equals("compare"))
                .map(Erasure::describe)
                .sorted()
                .toList();
    }

    private static String describe(Method m) {
        return (m.isBridge() ? "puente " : "") + "compare(" + m.getParameterTypes()[0].getSimpleName() + ")";
    }
}
