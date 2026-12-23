package dev.raul.oskar.learning.java.reflection;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Un {@code @Transactional} casero con {@link Proxy} para mostrar cómo lo hace Spring: el proxy abre la transacción al
 * <em>entrar</em> y hace commit al <em>salir</em> del método; deshace solo con excepciones no comprobadas, salvo que
 * {@code rollbackFor} diga otra cosa; y una llamada interna ({@code this.metodo()}) no pasa por el proxy.
 */
public final class Transactions {

    /** La anotación que lee el proxy. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Transactional {
        Class<? extends Throwable>[] rollbackFor() default {};
    }

    /** El registro de lo que hizo el "gestor de transacciones". */
    public static final class Log {
        public final List<String> events = new ArrayList<>();
    }

    private Transactions() {
    }

    /** Envuelve {@code target} en un proxy JDK de la interfaz {@code api}. */
    public static <T> T proxy(Class<T> api, T target, Log log) {
        InvocationHandler handler = (proxy, method, args) -> {
            Method impl = target.getClass().getMethod(method.getName(), method.getParameterTypes());
            Transactional tx = impl.getAnnotation(Transactional.class);
            if (tx == null) {
                return invoke(method, target, args);
            }
            log.events.add("begin " + method.getName());
            try {
                Object result = invoke(method, target, args);
                log.events.add("commit " + method.getName());
                return result;
            } catch (Throwable t) {
                boolean rollback = t instanceof RuntimeException || t instanceof Error || matches(tx.rollbackFor(), t);
                log.events.add((rollback ? "rollback " : "commit ") + method.getName());
                throw t;
            }
        };
        return api.cast(Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[] {api}, handler));
    }

    private static Object invoke(Method method, Object target, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause(); // la excepción original, no el envoltorio de la reflexión
        }
    }

    private static boolean matches(Class<? extends Throwable>[] types, Throwable t) {
        for (Class<? extends Throwable> type : types) {
            if (type.isInstance(t)) {
                return true;
            }
        }
        return false;
    }
}
