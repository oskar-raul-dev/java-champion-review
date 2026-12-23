package dev.raul.oskar.learning.java.annotationprocessing.usage;

import dev.raul.oskar.learning.java.annotationprocessing.processor.Provides;
import java.util.ServiceLoader;

/** Un descuento que se descubre con {@link ServiceLoader}; nadie escribió su {@code META-INF/services}. */
public interface Discount {

    long centsOff(Order order);

    /** La suma de todos los descuentos registrados. */
    static long total(Order order) {
        return ServiceLoader.load(Discount.class).stream().mapToLong(p -> p.get().centsOff(order)).sum();
    }

    /** 50 pesos con cualquier cupón. */
    @Provides(Discount.class)
    final class Coupon implements Discount {
        @Override
        public long centsOff(Order order) {
            return order.coupon().isPresent() ? 5_000 : 0;
        }
    }

    /** 10 % a partir de 1,000 pesos. */
    @Provides(Discount.class)
    final class Volume implements Discount {
        @Override
        public long centsOff(Order order) {
            return order.totalCents() >= 100_000 ? order.totalCents() / 10 : 0;
        }
    }
}
