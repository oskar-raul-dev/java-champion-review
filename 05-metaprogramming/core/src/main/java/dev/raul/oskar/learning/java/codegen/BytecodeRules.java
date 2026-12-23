package dev.raul.oskar.learning.java.codegen;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.Callable;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.implementation.FixedValue;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.SuperCall;
import net.bytebuddy.matcher.ElementMatchers;

/** Clases sin fuente: ByteBuddy emite el bytecode directamente. Es lo que usan Mockito y Hibernate. */
public final class BytecodeRules {

    private BytecodeRules() {
    }

    /** Una {@link PriceRule} que siempre da el mismo precio. */
    public static PriceRule fixed(long cents) {
        try (var unloaded = new ByteBuddy().subclass(PriceRule.class)
                .method(ElementMatchers.named("apply")).intercept(FixedValue.value(cents)).make()) {
            return newInstance(unloaded.load(PriceRule.class.getClassLoader()).getLoaded());
        }
    }

    /**
     * Una subclase de {@code type} que anota cada llamada antes de seguir con el método original. A diferencia de
     * {@code java.lang.reflect.Proxy}, sirve con clases y no solo con interfaces.
     */
    public static <T> T recording(Class<T> type, List<String> calls) {
        try (var unloaded = new ByteBuddy().subclass(type)
                .method(ElementMatchers.isDeclaredBy(type)).intercept(MethodDelegation.to(new Recorder(calls))).make()) {
            return newInstance(unloaded.load(type.getClassLoader()).getLoaded());
        }
    }

    private static <T> T newInstance(Class<? extends T> type) {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** ByteBuddy elige el método por sus anotaciones; tiene que ser público para la clase generada. */
    public static final class Recorder {
        private final List<String> calls;

        Recorder(List<String> calls) {
            this.calls = calls;
        }

        @RuntimeType
        public Object intercept(@Origin Method method, @SuperCall Callable<?> original) throws Exception {
            calls.add(method.getName());
            return original.call();
        }
    }
}
