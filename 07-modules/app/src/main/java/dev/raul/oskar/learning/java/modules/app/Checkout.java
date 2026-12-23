package dev.raul.oskar.learning.java.modules.app;

import dev.raul.oskar.learning.java.modules.api.PaymentProvider;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.TreeMap;

/** Descubre los medios de pago con {@link ServiceLoader} y calcula comisiones sin conocer ninguna clase concreta. */
public final class Checkout {

    private Checkout() {
    }

    public static Map<String, Long> feesFor(long amountCents) {
        Map<String, Long> fees = new TreeMap<>();
        for (PaymentProvider p : ServiceLoader.load(PaymentProvider.class)) {
            fees.put(p.name(), p.feeCents(amountCents));
        }
        return fees;
    }

    /** Intenta leer por reflexión la constante privada de la clase interna de la API. */
    public static String peekInternal() {
        try {
            Class<?> rounding = Class.forName("dev.raul.oskar.learning.java.modules.api.internal.Rounding");
            var field = rounding.getDeclaredField("SECRET");
            field.setAccessible(true); // en el module path: InaccessibleObjectException
            return "accedí: " + field.get(null);
        } catch (RuntimeException | ReflectiveOperationException e) {
            return "bloqueado: " + e.getClass().getSimpleName();
        }
    }
}
