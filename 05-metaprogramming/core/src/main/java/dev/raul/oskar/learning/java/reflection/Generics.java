package dev.raul.oskar.learning.java.reflection;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Los genéricos en runtime: el borrado quita el tipo de los <em>objetos</em> ({@code new ArrayList<String>()} es solo
 * un {@code ArrayList}), pero las <em>declaraciones</em> (campos, firmas, superclases) lo guardan en el .class y la
 * reflexión lo lee: {@code ParameterizedType}, {@code TypeVariable}, {@code WildcardType}.
 */
public final class Generics {

    /** Un catálogo con tipos genéricos en sus declaraciones. */
    public static final class Catalog<T extends Comparable<T>> {
        public Map<String, List<Integer>> stockBySku;
        public List<? extends Number> prices;
        public T best;
    }

    /**
     * El <em>super type token</em> (Neal Gafter, lo usan Jackson y Guice): una subclase anónima fija el argumento de
     * tipo en su superclase, donde el borrado no llega.
     */
    public abstract static class TypeRef<T> {
        private final Type type;

        protected TypeRef() {
            this.type = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        }

        public Type type() {
            return type;
        }
    }

    private Generics() {
    }
}
