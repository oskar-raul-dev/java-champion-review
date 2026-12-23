package dev.raul.oskar.learning.java.persistence;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * El proxy que envuelve un servicio y abre la transacción alrededor de los métodos con {@link Tx}. Spring hace lo
 * mismo con un proxy dinámico de JDK (si hay interfaz) o con una subclase generada (CGLIB, ByteBuddy). Consecuencias
 * que salen de aquí: {@code @Transactional} no funciona en métodos privados ni en llamadas {@code this.otro()}
 * (<em>self-invocation</em>), porque esas llamadas nunca pasan por el proxy.
 */
public final class TxProxy {

    private TxProxy() {
    }

    public static <I> I create(Class<I> api, I target, TxManager tx) {
        Object proxy = Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[] {api}, (self, method, args) -> {
            Method impl = target.getClass().getMethod(method.getName(), method.getParameterTypes());
            Tx annotation = impl.getAnnotation(Tx.class);
            if (annotation == null) {
                return invoke(method, target, args);
            }
            return tx.execute(annotation.requiresNew(), () -> invoke(method, target, args));
        });
        return api.cast(proxy);
    }

    private static Object invoke(Method method, Object target, Object[] args) throws Exception {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception cause) {
                throw cause; // la excepción del servicio, no el envoltorio de la reflexión
            }
            throw (Error) e.getCause();
        }
    }
}
