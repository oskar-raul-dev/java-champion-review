package dev.raul.oskar.learning.java.reflection;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

/**
 * {@code MethodHandles} [7]: referencias tipadas a métodos y campos que la JVM puede optimizar como una llamada
 * directa cuando están en un {@code static final}. Los permisos se revisan una vez, al crear el handle con un
 * {@code Lookup}, no en cada llamada como en {@code Method.invoke}. Desde Java 18 (JEP 416), la reflexión clásica está
 * implementada sobre method handles.
 */
public final class Handles {

    /** Un handle a {@code Product.discount(int)}, resuelto una vez. */
    public static final MethodHandle DISCOUNT;
    /** Un handle de lectura y escritura al campo privado {@code priceCents}. */
    public static final VarHandle PRICE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            DISCOUNT = lookup.findVirtual(Product.class, "discount", MethodType.methodType(void.class, int.class));
            // privateLookupIn: un Lookup con acceso privado a Product (mismo módulo, así que está permitido)
            PRICE = MethodHandles.privateLookupIn(Product.class, lookup).findVarHandle(Product.class, "priceCents", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Handles() {
    }

    public static void discount(Product p, int percent) throws Throwable {
        DISCOUNT.invokeExact(p, percent); // invokeExact: la firma del sitio de llamada debe coincidir exactamente
    }
}
