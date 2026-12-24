package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

/** Lo que comparten las pruebas de los hitos. La JVM de verdad es el oráculo: cada método se corre en las dos y se compara. */
final class Guests {

    private static final String PACKAGE = "dev/raul/oskar/learning/java/interpreter/guest/";

    private Guests() {
    }

    /** Los bytes de las clases del paquete {@code guest}; {@code null} para todo lo demás. */
    static byte[] bytes(String internalName) {
        if (!internalName.startsWith(PACKAGE)) {
            return null;
        }
        try (InputStream in = Guests.class.getResourceAsStream("/" + internalName + ".class")) {
            return in == null ? null : in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String internalName(Class<?> type) {
        return type.getName().replace('.', '/');
    }

    static Interpreter interpreter() {
        return new Interpreter(Guests::bytes, Interpreter.Limits.DEFAULT);
    }

    static Object run(Interpreter interpreter, Class<?> guest, String name, Object... arguments) {
        return interpreter.run(internalName(guest), name, descriptor(find(guest, name)), arguments);
    }

    /** Corre el método en los dos sitios y exige el mismo resultado, del mismo tipo. */
    static void assertSame(Class<?> guest, String name, Object... arguments) {
        Object expected;
        try {
            expected = find(guest, name).invoke(null, arguments);
        } catch (InvocationTargetException | IllegalAccessException e) {
            throw new AssertionError("la JVM de verdad falló", e);
        }
        assertThat(run(interpreter(), guest, name, arguments))
                .as("%s.%s%s", guest.getSimpleName(), name, Arrays.deepToString(arguments)).isEqualTo(expected);
    }

    private static Method find(Class<?> guest, String name) {
        return Arrays.stream(guest.getDeclaredMethods()).filter(method -> method.getName().equals(name)).findFirst()
                .orElseThrow();
    }

    private static String descriptor(Method method) {
        return MethodType.methodType(method.getReturnType(), method.getParameterTypes()).toMethodDescriptorString();
    }
}
