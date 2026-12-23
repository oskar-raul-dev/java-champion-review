package dev.raul.oskar.learning.java.testingtools;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Un repositorio JDBC escrito para PostgreSQL: el <em>upsert</em> con {@code INSERT ... ON CONFLICT}. H2 no lo entiende
 * en su modo normal, y en modo PostgreSQL lo imita a medias: probar contra H2 prueba otra base. Testcontainers corre
 * la misma versión de PostgreSQL que producción en un contenedor desechable.
 */
public final class StockTable {

    private final Connection connection;

    public StockTable(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement s = connection.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS stock (sku VARCHAR(8) PRIMARY KEY, quantity INT NOT NULL)");
        }
    }

    /** Suma unidades; crea la fila si no existe. Una sola sentencia atómica. */
    public void add(String sku, int quantity) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO stock (sku, quantity) VALUES (?, ?) "
                        + "ON CONFLICT (sku) DO UPDATE SET quantity = stock.quantity + EXCLUDED.quantity")) {
            ps.setString(1, sku);
            ps.setInt(2, quantity);
            ps.executeUpdate();
        }
    }

    public int quantity(String sku) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT quantity FROM stock WHERE sku = ?")) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
