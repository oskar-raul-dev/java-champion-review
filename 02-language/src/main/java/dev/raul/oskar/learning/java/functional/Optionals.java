package dev.raul.oskar.learning.java.functional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@code Optional} [8] como tipo de retorno de "puede no haber resultado" (EJ-55), con lo que se agregó después:
 * {@code or}, {@code ifPresentOrElse} y {@code stream} [9], {@code orElseThrow()} [10] e {@code isEmpty} [11].
 */
public final class Optionals {

    private Optionals() {
    }

    public record Customer(String email, String phone) {
    }

    /** Buscar devuelve {@code Optional}, nunca {@code null}. */
    public static Optional<Customer> findByEmail(Map<String, Customer> customers, String email) {
        return Optional.ofNullable(customers.get(email));
    }

    /** Encadenar sin {@code if}: el teléfono del cliente, o un valor por defecto. */
    public static String phoneOrDefault(Map<String, Customer> customers, String email) {
        return findByEmail(customers, email)
                .map(Customer::phone)
                .filter(p -> !p.isBlank())
                .orElse("sin teléfono");
    }

    /** {@code or} [9]: si no está en la caché, buscar en la base (otra fuente que también puede fallar). */
    public static Optional<Customer> fromCacheOrDatabase(Map<String, Customer> cache, Map<String, Customer> db, String email) {
        return findByEmail(cache, email).or(() -> findByEmail(db, email));
    }

    /** {@code stream} [9]: de una lista de búsquedas, solo las que encontraron algo. */
    public static List<Customer> found(Map<String, Customer> customers, List<String> emails) {
        return emails.stream().map(e -> findByEmail(customers, e)).flatMap(Optional::stream).toList();
    }

    /**
     * La trampa de {@code orElse}: su argumento se evalúa <b>siempre</b>, aunque haya valor. Con algo caro o con
     * efectos (una consulta, un {@code new} pesado), {@code orElseGet} con un {@code Supplier}.
     */
    public static <T> T orElseEvaluatesEagerly(Optional<T> value, Supplier<T> fallback, boolean lazy) {
        return lazy ? value.orElseGet(fallback) : value.orElse(fallback.get());
    }
}
