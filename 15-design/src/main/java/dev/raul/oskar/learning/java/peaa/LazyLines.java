package dev.raul.oskar.learning.java.peaa;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * <b>Lazy Load</b> como <em>value holder</em>: las líneas de un pedido se cargan la primera vez que alguien las pide.
 * Ahorra consultas si nadie las usa; en un bucle sobre muchos pedidos, provoca el N+1 (una consulta por pedido) que
 * Hibernate tiene con sus colecciones LAZY.
 */
public final class LazyLines {

    /** Una línea de pedido. */
    public record Line(String sku, int quantity) {
    }

    /** Un pedido cuyas líneas se cargan bajo demanda. */
    public static final class Order {
        private final long id;
        private final Supplier<List<Line>> loader;
        private List<Line> lines;

        Order(long id, Supplier<List<Line>> loader) {
            this.id = id;
            this.loader = loader;
        }

        public List<Line> lines() {
            if (lines == null) {
                lines = loader.get(); // la consulta ocurre aquí, no al crear el pedido
            }
            return lines;
        }

        public long id() {
            return id;
        }
    }

    private LazyLines() {
    }

    public static Order load(Db db, long orderId) {
        return new Order(orderId, () -> {
            try (PreparedStatement ps = db.connection().prepareStatement(
                    "SELECT sku, quantity FROM order_line WHERE order_id = ? ORDER BY id")) {
                ps.setLong(1, orderId);
                db.counted();
                List<Line> lines = new ArrayList<>();
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lines.add(new Line(rs.getString(1), rs.getInt(2)));
                    }
                }
                return lines;
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
        });
    }
}
