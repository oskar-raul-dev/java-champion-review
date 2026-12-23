package dev.raul.oskar.learning.java.peaa;

import java.util.Map;

/**
 * <b>Special Case</b> (y su pariente Null Object): en lugar de devolver {@code null} cuando el cliente no existe, se
 * devuelve un objeto que se comporta como "cliente desconocido". El código que lo usa no tiene que preguntar
 * {@code if (customer != null)} en cada lugar.
 */
public final class Customers {

    public sealed interface Customer permits Known, Unknown {
        String greeting();

        int discountPercent();
    }

    public record Known(String name, boolean vip) implements Customer {
        @Override
        public String greeting() {
            return "Hola, " + name;
        }

        @Override
        public int discountPercent() {
            return vip ? 10 : 0;
        }
    }

    /** El caso especial: sin nombre, sin descuento, con un saludo genérico. */
    public enum Unknown implements Customer {
        INSTANCE;

        @Override
        public String greeting() {
            return "Hola";
        }

        @Override
        public int discountPercent() {
            return 0;
        }
    }

    private final Map<String, Known> byEmail;

    public Customers(Map<String, Known> byEmail) {
        this.byEmail = Map.copyOf(byEmail);
    }

    public Customer find(String email) {
        Known c = byEmail.get(email);
        return c != null ? c : Unknown.INSTANCE;
    }
}
