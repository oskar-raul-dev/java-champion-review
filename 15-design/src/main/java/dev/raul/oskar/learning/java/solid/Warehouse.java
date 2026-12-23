package dev.raul.oskar.learning.java.solid;

import java.util.HashMap;
import java.util.Map;

/**
 * ISP: una interfaz "gorda" obliga a quien solo reserva a depender también de envíos y reportes, y a quien la
 * implementa para una prueba a escribir métodos que no usa ({@code throw new UnsupportedOperationException()}: un
 * olor que avisa). Las interfaces de rol separan lo que cada cliente necesita.
 */
public final class Warehouse {

    /** La interfaz gorda. */
    public interface FatWarehouse {
        boolean reserve(String sku, int quantity);

        String ship(String orderId);

        String dailyReport();
    }

    /** Las interfaces de rol: cada cliente pide solo la suya. */
    public interface StockReservation {
        boolean reserve(String sku, int quantity);
    }

    public interface Shipping {
        String ship(String orderId);
    }

    public interface Reporting {
        String dailyReport();
    }

    /** Una implementación real puede cumplir los tres roles a la vez. */
    public static final class InMemoryWarehouse implements StockReservation, Shipping, Reporting {
        private final Map<String, Integer> stock = new HashMap<>();
        private int shipped;

        public InMemoryWarehouse with(String sku, int units) {
            stock.put(sku, units);
            return this;
        }

        @Override
        public boolean reserve(String sku, int quantity) {
            int available = stock.getOrDefault(sku, 0);
            if (available < quantity) {
                return false;
            }
            stock.put(sku, available - quantity);
            return true;
        }

        @Override
        public String ship(String orderId) {
            shipped++;
            return "SHP-" + orderId.substring(4);
        }

        @Override
        public String dailyReport() {
            return shipped + " envíos";
        }
    }

    private Warehouse() {
    }

    /** Un cliente que solo reserva: con la interfaz de rol, una lambda basta como doble de prueba. */
    public static int reserveAll(StockReservation stock, String sku, int orders) {
        int reserved = 0;
        for (int i = 0; i < orders; i++) {
            if (stock.reserve(sku, 1)) {
                reserved++;
            }
        }
        return reserved;
    }
}
