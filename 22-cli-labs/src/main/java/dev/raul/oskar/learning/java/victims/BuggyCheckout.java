package dev.raul.oskar.learning.java.victims;

import java.util.List;

/**
 * Víctima para {@code jdb}: el total de un pedido sale mal. Cada línea tiene un descuento en porcentaje, pero
 * {@link #discount} divide enteros antes de multiplicar y los descuentos menores a 100 % se vuelven 0.
 *
 * <pre>
 * jdb -classpath 22-cli-labs/target/classes dev.raul.oskar.learning.java.victims.BuggyCheckout
 * &gt; stop in dev.raul.oskar.learning.java.victims.BuggyCheckout.discount
 * &gt; run
 * &gt; locals
 * </pre>
 */
public final class BuggyCheckout {

    /** Una línea del pedido: precio unitario en centavos, cantidad y descuento en porcentaje (0 a 100). */
    record Line(String sku, long unitCents, int quantity, int discountPercent) {
    }

    private BuggyCheckout() {
    }

    public static void main(String[] args) {
        List<Line> lines = List.of(
                new Line("CAFE-250", 12_000, 2, 10),
                new Line("TAZA-01", 8_500, 1, 0),
                new Line("FILTRO-100", 4_000, 3, 25));
        long total = total(lines);
        System.out.println("Total: " + total + " centavos (esperado: 39100)");
    }

    static long total(List<Line> lines) {
        long total = 0;
        for (Line line : lines) {
            long gross = line.unitCents() * line.quantity();
            total += gross - discount(gross, line.discountPercent());
        }
        return total;
    }

    /** El error: {@code percent / 100} es división entera, así que 10 / 100 da 0. */
    static long discount(long grossCents, int percent) {
        long factor = percent / 100;
        return grossCents * factor;
    }
}
