package dev.raul.oskar.learning.java.mockito;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;

/**
 * El primer ladrillo de cualquier librería de mocks: un {@code Proxy} dinámico del JDK que intercepta cada llamada a
 * una interfaz y la anota. Mockito hace lo mismo, con ByteBuddy para poder interceptar también clases (subclases
 * generadas o, con el mock maker inline, retransformando la clase original con un agente). El resto
 * ({@code when}, matchers, {@code verify}) es el ⚡ de la lección.
 */
public final class Recorder {

    /** Una llamada interceptada. */
    public record Call(String method, List<Object> args) {
    }

    private Recorder() {
    }

    /** Crea un doble de {@code type} que anota sus llamadas en {@code calls} y devuelve valores por defecto. */
    public static <T> T recording(Class<T> type, List<Call> calls) {
        InvocationHandler handler = (Object proxy, Method method, Object[] args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> "Recorder(" + type.getSimpleName() + ")";
                };
            }
            calls.add(new Call(method.getName(), args == null ? List.of() : Arrays.asList(args)));
            return defaultValue(method.getReturnType()); // como Mockito: 0, false, null, colecciones vacías…
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive() || type == void.class) {
            return type == List.class ? List.of() : null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == double.class) {
            return 0.0;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        return 0;
    }
}
