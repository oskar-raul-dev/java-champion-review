package dev.raul.oskar.learning.java.solid;

/**
 * Ley de Demeter y <em>Tell, Don't Ask</em>: el que pregunta por la cadena
 * {@code order.customer().address().country()} depende de la forma de tres clases; el que le pide al pedido la
 * respuesta ({@code order.shipsTo("MX")}) depende de una. Cuando la dirección cambie de forma, solo cambia
 * {@link Order#shipsTo}.
 */
public final class Demeter {

    public record Address(String street, String country) {
    }

    public record Customer(String name, Address address) {
    }

    public record Order(String id, Customer customer, long totalCents) {

        /** Tell, don't ask: la pregunta vive donde están los datos (experto en información, GRASP). */
        public boolean shipsTo(String country) {
            return customer.address().country().equals(country);
        }
    }

    private Demeter() {
    }

    /** Pregunta por la cadena: tres clases acopladas a quien llama. */
    public static long totalShippedToAsking(Iterable<Order> orders, String country) {
        long total = 0;
        for (Order o : orders) {
            if (o.customer().address().country().equals(country)) {
                total += o.totalCents();
            }
        }
        return total;
    }

    /** Le pide al pedido: una sola clase acoplada. */
    public static long totalShippedToTelling(Iterable<Order> orders, String country) {
        long total = 0;
        for (Order o : orders) {
            if (o.shipsTo(country)) {
                total += o.totalCents();
            }
        }
        return total;
    }
}
