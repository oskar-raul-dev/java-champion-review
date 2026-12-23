package dev.raul.oskar.learning.java.peaa;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * <b>Table Data Gateway</b>: un objeto por tabla con todo su SQL; devuelve filas (aquí, records sin comportamiento).
 * Es la base sobre la que se construyen Data Mapper y Active Record, y lo que hacen a mano los DAO de toda la vida.
 */
public final class ProductGateway {

    /** Una fila de la tabla: datos, sin reglas. */
    public record ProductRow(long id, String sku, long priceCents, long version) {
    }

    private final Db db;

    public ProductGateway(Db db) {
        this.db = db;
    }

    public long insert(String sku, long priceCents) throws SQLException {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "INSERT INTO product (sku, price_cents) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sku);
            ps.setLong(2, priceCents);
            db.counted();
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    public Optional<ProductRow> find(long id) throws SQLException {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "SELECT id, sku, price_cents, version FROM product WHERE id = ?")) {
            ps.setLong(1, id);
            db.counted();
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new ProductRow(rs.getLong(1), rs.getString(2), rs.getLong(3), rs.getLong(4)))
                        : Optional.empty();
            }
        }
    }

    /**
     * <b>Optimistic Offline Lock</b>: actualiza solo si la versión no cambió desde que se leyó; si cambió, no toca nada y
     * devuelve {@code false} (otro usuario ganó). Es el {@code @Version} de JPA (lección {@code persistence}).
     */
    public boolean updatePrice(long id, long priceCents, long expectedVersion) throws SQLException {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "UPDATE product SET price_cents = ?, version = version + 1 WHERE id = ? AND version = ?")) {
            ps.setLong(1, priceCents);
            ps.setLong(2, id);
            ps.setLong(3, expectedVersion);
            db.counted();
            return ps.executeUpdate() == 1;
        }
    }
}
