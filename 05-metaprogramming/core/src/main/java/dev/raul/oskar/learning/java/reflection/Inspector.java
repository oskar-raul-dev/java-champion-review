package dev.raul.oskar.learning.java.reflection;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

/**
 * Las piezas básicas de la reflexión: obtener un {@code Class} de cuatro formas y describir sus miembros con
 * {@link Modifier}. Es lo que hace cualquier framework al arrancar: mirar tus clases sin conocerlas al compilar.
 */
public final class Inspector {

    private Inspector() {
    }

    /** Las cuatro formas de llegar al mismo {@code Class}: todas devuelven la misma instancia. */
    public static List<Class<?>> fourWays(Object instance) throws ClassNotFoundException {
        Class<?> literal = Product.class;                                   // 1. literal de clase
        Class<?> runtime = instance.getClass();                             // 2. desde un objeto
        Class<?> byName = Class.forName(Product.class.getName());           // 3. por nombre (inicializa la clase)
        Class<?> byLoader = Inspector.class.getClassLoader()
                .loadClass(Product.class.getName());                         // 4. con un classloader (no inicializa)
        return List.of(literal, runtime, byName, byLoader);
    }

    /** Una línea por campo: modificadores, tipo y nombre, como un {@code javap} pequeño. */
    public static List<String> fields(Class<?> type) {
        return Arrays.stream(type.getDeclaredFields())
                .filter(f -> !f.isSynthetic())
                .map(Inspector::describe)
                .toList();
    }

    /** Los métodos públicos declarados (sin heredados), ordenados por nombre. */
    public static List<String> publicMethods(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods())
                .filter(m -> Modifier.isPublic(m.getModifiers()))
                .map(Method::getName)
                .sorted()
                .toList();
    }

    private static String describe(Field f) {
        return (Modifier.toString(f.getModifiers()) + " " + f.getType().getSimpleName() + " " + f.getName()).strip();
    }
}
