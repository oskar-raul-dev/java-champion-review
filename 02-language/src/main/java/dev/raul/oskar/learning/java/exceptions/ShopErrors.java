package dev.raul.oskar.learning.java.exceptions;

import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.Map;
import java.util.Objects;

/**
 * Una jerarquía de errores de dominio para la Tienda ({@code docs/Casos.md}) y la traducción entre capas: el
 * repositorio habla de SQL; el servicio habla de inventario y conserva la causa (EJ-73).
 */
public final class ShopErrors {

    private ShopErrors() {
    }

    /** Raíz de los errores de dominio: unchecked, con un código estable para la API y los logs. */
    public abstract static class ShopException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        protected ShopException(String message, Throwable cause) {
            super(message, cause);
        }

        public abstract String code();
    }

    /** Error de negocio esperado: no hay stock suficiente. Incluye los datos del fallo en el mensaje (EJ-75). */
    public static final class OutOfStockException extends ShopException {
        private static final long serialVersionUID = 1L;
        private final String sku;

        public OutOfStockException(String sku, int requested, int available) {
            super("sin stock de " + sku + ": pedidas " + requested + ", disponibles " + available, null);
            this.sku = sku;
        }

        public String sku() {
            return sku;
        }

        @Override
        public String code() {
            return "OUT_OF_STOCK";
        }
    }

    /** Error técnico traducido: el inventario no respondió. Conserva la {@code SQLException} como causa. */
    public static final class InventoryUnavailableException extends ShopException {
        private static final long serialVersionUID = 1L;

        public InventoryUnavailableException(String sku, Throwable cause) {
            super("inventario no disponible al consultar " + sku, cause);
        }

        @Override
        public String code() {
            return "INVENTORY_UNAVAILABLE";
        }
    }

    /** Capa de datos: habla JDBC y lanza {@code SQLException} (checked). */
    public interface StockRepository {
        int available(String sku) throws SQLException;
    }

    /** Un repositorio en memoria que puede simular una caída de la base. */
    public static StockRepository repository(Map<String, Integer> stock, boolean databaseDown) {
        return sku -> {
            if (databaseDown) {
                throw new SQLTransientConnectionException("connection refused", "08001");
            }
            return stock.getOrDefault(sku, 0);
        };
    }

    /** Capa de servicio: traduce la {@code SQLException} a un error de dominio y valida la regla de negocio. */
    public static final class InventoryService {
        private final StockRepository repository;

        public InventoryService(StockRepository repository) {
            this.repository = Objects.requireNonNull(repository);
        }

        public void reserve(String sku, int quantity) {
            int available;
            try {
                available = repository.available(sku);
            } catch (SQLException e) {
                throw new InventoryUnavailableException(sku, e); // traducir, nunca tragar ni perder la causa
            }
            if (available < quantity) {
                throw new OutOfStockException(sku, quantity, available);
            }
        }
    }

    /** La causa raíz de una cadena de excepciones. */
    public static Throwable rootCause(Throwable t) {
        Throwable current = t;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }
}
