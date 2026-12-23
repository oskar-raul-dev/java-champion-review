package dev.raul.oskar.learning.java.patterns;

/**
 * Patrones en {@code switch} y patrones de record [21] sobre una jerarquía sellada. El compilador sabe que
 * {@link Method} solo tiene tres implementaciones, así que un {@code switch} que las cubre no necesita
 * {@code default}, y uno que olvida alguna no compila.
 */
public final class Payments {

    private Payments() {
    }

    public sealed interface Method permits Card, Transfer, Cash {
    }

    public record Card(String brand, String last4, boolean international) implements Method {
    }

    public record Transfer(String bank, String clabe) implements Method {
    }

    public record Cash() implements Method {
    }

    /**
     * La comisión en centavos. Muestra patrones de record (deconstruyen los componentes), guardas con {@code when}
     * y el orden: un caso más específico va antes que uno más general (si no, el compilador lo marca como dominado).
     */
    public static long feeCents(Method method, long amountCents) {
        return switch (method) {
            case Card(String brand, var last4, boolean intl) when intl -> amountCents * 45 / 1000; // 4.5 %
            case Card(var brand, var last4, var intl) when brand.equals("AMEX") -> amountCents * 35 / 1000;
            case Card c -> amountCents * 29 / 1000;                    // cualquier otra tarjeta: 2.9 %
            case Transfer(var bank, var clabe) when clabe.length() != 18 ->
                    throw new IllegalArgumentException("CLABE inválida: " + clabe);
            case Transfer t -> 500;                                    // tarifa fija
            case Cash cash -> 0;
        };
    }

    /** {@code case null} [21]: sin él, un {@code switch} sobre {@code null} lanza {@link NullPointerException}. */
    public static String describe(Method method) {
        return switch (method) {
            case null -> "sin medio de pago";
            case Card(var brand, var last4, var intl) -> brand + " ****" + last4;
            case Transfer(var bank, var clabe) -> "transferencia " + bank;
            case Cash c -> "efectivo";
        };
    }

    /** {@code instanceof} con patrón [16]: prueba, convierte y nombra en un paso. */
    public static boolean isInternationalCard(Object o) {
        return o instanceof Card c && c.international(); // c existe solo donde el patrón ya coincidió
    }
}
