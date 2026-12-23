package dev.raul.oskar.learning.java.patterns;

/**
 * Patrones de record anidados: deconstruir un pedido, su cliente y su dirección en un solo {@code case}, con
 * {@code var} donde el tipo no importa. Es lo que reemplaza a una cadena de getters con {@code if}.
 */
public final class Orders {

    private Orders() {
    }

    public enum Country { MX, US, CA }

    public record Address(String city, Country country) {
    }

    public record Customer(String name, Address address, boolean vip) {
    }

    public record Order(Customer customer, long totalCents) {
    }

    public static long shippingCents(Order order) {
        return switch (order) {
            case Order(Customer(var name, var address, var vip), var total) when vip -> 0;
            case Order(Customer(var n, Address(var city, Country country), var v), long total)
                    when country == Country.MX && total >= 50_000 -> 0;
            case Order(Customer(var n, Address(var city, var country), var v), var total)
                    when country == Country.MX -> 9_900;
            case Order o -> 29_900; // EE. UU. y Canadá
        };
    }

    /** Lo mismo antes de 21, con getters e {@code if}: más largo y fácil de desordenar. */
    public static long shippingCentsOld(Order order) {
        if (order.customer().vip()) {
            return 0;
        }
        if (order.customer().address().country() == Country.MX) {
            return order.totalCents() >= 50_000 ? 0 : 9_900;
        }
        return 29_900;
    }
}
