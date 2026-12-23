package dev.raul.oskar.learning.java.architecture.adapters.jdbc;

import dev.raul.oskar.learning.java.architecture.domain.Order;
import dev.raul.oskar.learning.java.architecture.domain.OrderId;
import dev.raul.oskar.learning.java.architecture.domain.OrderLine;
import dev.raul.oskar.learning.java.architecture.domain.OrderRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** El mismo puerto con JDBC sobre H2: el dominio y el caso de uso no cambian una línea. */
public final class JdbcOrders implements OrderRepository {

    private final Connection connection;

    public JdbcOrders(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement s = connection.createStatement()) {
            s.execute("CREATE SEQUENCE IF NOT EXISTS order_ids");
            s.execute("CREATE TABLE IF NOT EXISTS orders (id BIGINT PRIMARY KEY, customer VARCHAR(80), status VARCHAR(10))");
            s.execute("CREATE TABLE IF NOT EXISTS order_lines (order_id BIGINT, sku VARCHAR(8), quantity INT, unit_cents BIGINT)");
        }
    }

    @Override
    public OrderId nextId() {
        try (Statement s = connection.createStatement(); ResultSet rs = s.executeQuery("SELECT NEXT VALUE FOR order_ids")) {
            rs.next();
            return new OrderId(rs.getLong(1));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void save(Order order) {
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement head = connection.prepareStatement("MERGE INTO orders KEY (id) VALUES (?, ?, ?)");
                 PreparedStatement clear = connection.prepareStatement("DELETE FROM order_lines WHERE order_id = ?");
                 PreparedStatement line = connection.prepareStatement("INSERT INTO order_lines VALUES (?, ?, ?, ?)")) {
                head.setLong(1, order.id().value());
                head.setString(2, order.customer());
                head.setString(3, order.status().name());
                head.executeUpdate();
                clear.setLong(1, order.id().value());
                clear.executeUpdate();
                for (OrderLine l : order.lines()) {
                    line.setLong(1, order.id().value());
                    line.setString(2, l.sku());
                    line.setInt(3, l.quantity());
                    line.setLong(4, l.unitCents());
                    line.addBatch();
                }
                line.executeBatch();
            }
            connection.commit();
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
                // la excepción original importa más
            }
            throw new IllegalStateException(e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ignored) {
                // conexión rota
            }
        }
    }

    @Override
    public Optional<Order> byId(OrderId id) {
        try (PreparedStatement head = connection.prepareStatement("SELECT customer, status FROM orders WHERE id = ?");
             PreparedStatement lines = connection.prepareStatement(
                     "SELECT sku, quantity, unit_cents FROM order_lines WHERE order_id = ?")) {
            head.setLong(1, id.value());
            try (ResultSet h = head.executeQuery()) {
                if (!h.next()) {
                    return Optional.empty();
                }
                lines.setLong(1, id.value());
                List<OrderLine> loaded = new ArrayList<>();
                try (ResultSet l = lines.executeQuery()) {
                    while (l.next()) {
                        loaded.add(new OrderLine(l.getString(1), l.getInt(2), l.getLong(3)));
                    }
                }
                return Optional.of(Order.restore(id, h.getString(1), Order.Status.valueOf(h.getString(2)), loaded));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
