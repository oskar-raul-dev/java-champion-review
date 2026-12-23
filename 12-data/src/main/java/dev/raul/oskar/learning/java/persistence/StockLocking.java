package dev.raul.oskar.learning.java.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.locks.LockSupport;
import javax.sql.DataSource;

/**
 * Reservar stock sin sobreventa (invariante 3 de la Tienda) con cuatro estrategias en SQL. La ingenua lee, decide en
 * Java y escribe el resultado: dos hilos leen 1 y los dos reservan. Las otras tres no.
 */
public final class StockLocking {

    public enum Strategy {
        /** {@code SELECT} y luego {@code UPDATE ... SET available = ?}: lost update y sobreventa. */
        NAIVE,
        /** Un solo {@code UPDATE ... WHERE available >= ?}: la base decide y bloquea la fila lo justo. */
        ATOMIC_UPDATE,
        /** Lee la versión y escribe {@code WHERE version = ?}; si otro ganó, 0 filas y se reintenta. */
        OPTIMISTIC,
        /** {@code SELECT ... FOR UPDATE}: bloquea la fila hasta el commit; los demás esperan. */
        PESSIMISTIC
    }

    static final int MAX_RETRIES = 50;

    private StockLocking() {
    }

    public static void addStock(DataSource ds, String sku, int available) {
        Database.execute(ds, "INSERT INTO stock (sku, available, version) VALUES ('" + sku + "', " + available + ", 0)");
    }

    public static int available(DataSource ds, String sku) throws SQLException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT available FROM stock WHERE sku = ?")) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Intenta reservar {@code quantity} unidades; {@code true} si lo logró. */
    public static boolean reserve(DataSource ds, String sku, int quantity, Strategy strategy) throws SQLException {
        return switch (strategy) {
            case NAIVE -> naive(ds, sku, quantity);
            case ATOMIC_UPDATE -> atomic(ds, sku, quantity);
            case OPTIMISTIC -> optimistic(ds, sku, quantity);
            case PESSIMISTIC -> pessimistic(ds, sku, quantity);
        };
    }

    private static boolean naive(DataSource ds, String sku, int quantity) throws SQLException {
        try (Connection c = ds.getConnection()) {
            int available = readAvailable(c, sku, false);
            if (available < quantity) {
                return false;
            }
            LockSupport.parkNanos(1_000_000); // ensancha la ventana entre leer y escribir, como una llamada lenta
            try (PreparedStatement ps = c.prepareStatement("UPDATE stock SET available = ? WHERE sku = ?")) {
                ps.setInt(1, available - quantity);
                ps.setString(2, sku);
                ps.executeUpdate();
            }
            return true;
        }
    }

    private static boolean atomic(DataSource ds, String sku, int quantity) throws SQLException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE stock SET available = available - ? WHERE sku = ? AND available >= ?")) {
            ps.setInt(1, quantity);
            ps.setString(2, sku);
            ps.setInt(3, quantity);
            return ps.executeUpdate() == 1;
        }
    }

    private static boolean optimistic(DataSource ds, String sku, int quantity) throws SQLException {
        try (Connection c = ds.getConnection()) {
            for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
                int available;
                long version;
                try (PreparedStatement read = c.prepareStatement("SELECT available, version FROM stock WHERE sku = ?")) {
                    read.setString(1, sku);
                    try (ResultSet rs = read.executeQuery()) {
                        rs.next();
                        available = rs.getInt(1);
                        version = rs.getLong(2);
                    }
                }
                if (available < quantity) {
                    return false;
                }
                LockSupport.parkNanos(1_000_000);
                try (PreparedStatement write = c.prepareStatement(
                        "UPDATE stock SET available = ?, version = version + 1 WHERE sku = ? AND version = ?")) {
                    write.setInt(1, available - quantity);
                    write.setString(2, sku);
                    write.setLong(3, version);
                    if (write.executeUpdate() == 1) {
                        return true;
                    }
                }
                // 0 filas: alguien cambió la versión entre la lectura y la escritura; se vuelve a leer
            }
            throw new IllegalStateException("demasiada contención: " + MAX_RETRIES + " reintentos");
        }
    }

    private static boolean pessimistic(DataSource ds, String sku, int quantity) throws SQLException {
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try {
                int available = readAvailable(c, sku, true); // la fila queda bloqueada hasta el commit
                if (available < quantity) {
                    c.commit();
                    return false;
                }
                LockSupport.parkNanos(1_000_000);
                try (PreparedStatement ps = c.prepareStatement("UPDATE stock SET available = ? WHERE sku = ?")) {
                    ps.setInt(1, available - quantity);
                    ps.setString(2, sku);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private static int readAvailable(Connection c, String sku, boolean forUpdate) throws SQLException {
        String sql = "SELECT available FROM stock WHERE sku = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
