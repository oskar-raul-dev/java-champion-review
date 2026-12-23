package dev.raul.oskar.learning.java.mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * La taxonomía de Gerard Meszaros (<em>xUnit Test Patterns</em>), escrita a mano, sin librerías: un dummy, un stub, un
 * spy, un mock y un fake. Mockito genera los mismos objetos, pero ver los cinco escritos deja claro qué es cada uno.
 */
public final class Doubles {

    private Doubles() {
    }

    /** <b>Dummy</b>: se pasa porque la firma lo pide; si alguien lo usa, la prueba está mal. */
    public static final class DummyNotifier implements Checkout.Notifier {
        @Override
        public void send(String customer, String message) {
            throw new AssertionError("el dummy no debía usarse");
        }
    }

    /** <b>Stub</b>: respuestas fijas para empujar al código por un camino. */
    public static final class StubPayments implements Checkout.Payments {
        private final String chargeId;

        public StubPayments(String chargeId) {
            this.chargeId = chargeId;
        }

        @Override
        public String charge(String customer, long cents) {
            return chargeId;
        }
    }

    /** <b>Spy</b>: un stub que además anota cómo lo llamaron, para revisarlo después. */
    public static final class SpyNotifier implements Checkout.Notifier {
        public final List<String> sent = new ArrayList<>();

        @Override
        public void send(String customer, String message) {
            sent.add(customer + ": " + message);
        }
    }

    /** <b>Mock</b>: trae las expectativas de antemano y las verifica él mismo al final. */
    public static final class MockPayments implements Checkout.Payments {
        private final String expectedCustomer;
        private final long expectedCents;
        private int calls;

        public MockPayments(String expectedCustomer, long expectedCents) {
            this.expectedCustomer = expectedCustomer;
            this.expectedCents = expectedCents;
        }

        @Override
        public String charge(String customer, long cents) {
            calls++;
            if (!customer.equals(expectedCustomer) || cents != expectedCents) {
                throw new AssertionError("cargo inesperado: " + customer + " " + cents);
            }
            return "CH-1";
        }

        public void verify() {
            if (calls != 1) {
                throw new AssertionError("se esperaba un cargo y hubo " + calls);
            }
        }
    }

    /** <b>Fake</b>: una implementación que funciona de verdad, más simple que la real (un mapa en lugar de una base). */
    public static final class FakeStock implements Checkout.Stock {
        private final Map<String, Integer> units = new HashMap<>();

        public FakeStock with(String sku, int quantity) {
            units.put(sku, quantity);
            return this;
        }

        @Override
        public int available(String sku) {
            return units.getOrDefault(sku, 0);
        }

        @Override
        public void reserve(String sku, int quantity) {
            int left = available(sku) - quantity;
            if (left < 0) {
                throw new IllegalStateException("sin stock de " + sku);
            }
            units.put(sku, left);
        }
    }
}
