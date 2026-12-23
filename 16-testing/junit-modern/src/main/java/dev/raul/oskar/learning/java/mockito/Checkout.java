package dev.raul.oskar.learning.java.mockito;

import java.util.List;

/**
 * El código bajo prueba de la lección: un checkout con tres colaboradores (stock, pagos y avisos). Las pruebas lo
 * aíslan con dobles escritos a mano ({@link Doubles}) y con Mockito.
 */
public final class Checkout {

    /** Puerto de stock. */
    public interface Stock {
        int available(String sku);

        void reserve(String sku, int quantity);
    }

    /** Puerto de pagos. */
    public interface Payments {
        String charge(String customer, long cents); // devuelve el id del cargo
    }

    /** Puerto de avisos (un efecto sin respuesta: lo que se prueba es la interacción). */
    public interface Notifier {
        void send(String customer, String message);
    }

    /** Una línea del pedido. */
    public record Line(String sku, int quantity, long unitCents) {
    }

    /** El resultado del checkout. */
    public record Receipt(String chargeId, long totalCents) {
    }

    private final Stock stock;
    private final Payments payments;
    private final Notifier notifier;

    public Checkout(Stock stock, Payments payments, Notifier notifier) {
        this.stock = stock;
        this.payments = payments;
        this.notifier = notifier;
    }

    /** Valida el stock de todas las líneas, cobra, reserva y avisa; en ese orden. */
    public Receipt place(String customer, List<Line> lines) {
        for (Line l : lines) {
            if (stock.available(l.sku()) < l.quantity()) {
                throw new IllegalStateException("sin stock de " + l.sku());
            }
        }
        long total = lines.stream().mapToLong(l -> l.quantity() * l.unitCents()).sum();
        long withTax = total + TaxRules.taxFor(total);
        String chargeId = payments.charge(customer, withTax);
        lines.forEach(l -> stock.reserve(l.sku(), l.quantity()));
        new ReceiptPrinter().print(chargeId, withTax);
        notifier.send(customer, "Tu pedido " + chargeId + " está confirmado");
        return new Receipt(chargeId, withTax);
    }
}
