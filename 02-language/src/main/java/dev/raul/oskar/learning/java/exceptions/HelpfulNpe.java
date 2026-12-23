package dev.raul.oskar.learning.java.exceptions;

/**
 * Helpful NullPointerExceptions [14] (JEP 358, activas por defecto desde 15): el mensaje dice qué era {@code null}.
 * Los nombres de variables locales aparecen solo si la clase se compiló con información de depuración ({@code -g},
 * lo que Maven hace por defecto); sin ella salen como {@code <local4>}.
 */
public final class HelpfulNpe {

    private HelpfulNpe() {
    }

    public record Customer(String email) {
    }

    public record Order(Customer customer) {
    }

    /** Una cadena de llamadas: el mensaje dice cuál de los eslabones devolvió {@code null}. */
    public static int emailLength(Order order) {
        return order.customer().email().length();
    }

    /** Desenvolver un {@code null}: el mensaje nombra la variable local. */
    public static int unbox(Integer quantity) {
        int units = quantity;
        return units;
    }
}
