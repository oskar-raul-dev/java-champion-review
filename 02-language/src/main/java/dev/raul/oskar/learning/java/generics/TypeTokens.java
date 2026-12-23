package dev.raul.oskar.learning.java.generics;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Como el tipo genérico se borra, no se puede escribir {@code new T()}, {@code new T[n]} ni {@code instanceof T}.
 * Las salidas: pasar un <em>type token</em> ({@code Class<T>}) o, para tipos parametrizados que {@code Class} no puede
 * representar ({@code List<Order>}), un <em>super type token</em>: una subclase anónima que guarda su tipo en la
 * firma de su superclase (lo que hacen {@code TypeReference} de Jackson y {@code TypeToken} de Gson).
 */
public final class TypeTokens {

    private TypeTokens() {
    }

    /** Contenedor heterogéneo tipado (EJ-33): la clave es el {@code Class<T>} y el valor sale ya del tipo correcto. */
    public static final class Settings {
        private final Map<Class<?>, Object> values = new HashMap<>();

        public <T> void put(Class<T> type, T value) {
            values.put(type, type.cast(value)); // cast comprobado: rechaza un tipo crudo que haga trampa
        }

        public <T> T get(Class<T> type) {
            return type.cast(values.get(type));
        }
    }

    /** Super type token: {@code new TypeRef<List<String>>() {}} recuerda {@code List<String>} completo. */
    public abstract static class TypeRef<T> {
        private final Type type;

        protected TypeRef() {
            Type superclass = getClass().getGenericSuperclass();
            if (!(superclass instanceof ParameterizedType p)) {
                throw new IllegalStateException("crea la referencia con una subclase anónima: new TypeRef<...>() {}");
            }
            this.type = p.getActualTypeArguments()[0];
        }

        public Type type() {
            return type;
        }
    }

    /** {@code new T[n]} es imposible; con el token se crea el arreglo con reflexión. */
    @SuppressWarnings("unchecked") // seguro: Array.newInstance con el Class<T> recibido crea un T[]
    public static <T> T[] newArray(Class<T> type, int length) {
        return (T[]) java.lang.reflect.Array.newInstance(type, length);
    }
}
