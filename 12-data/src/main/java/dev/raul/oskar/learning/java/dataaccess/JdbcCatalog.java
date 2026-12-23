package dev.raul.oskar.learning.java.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/**
 * JDBC puro: todo a la vista y todo a mano. Conexión, sentencia, parámetros, recorrido del {@code ResultSet} y mapeo;
 * el SQL dinámico se arma concatenando con cuidado (los valores siempre como parámetros).
 */
public final class JdbcCatalog implements Catalog {

    private final DataSource dataSource;

    public JdbcCatalog(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Product> bySku(String sku) {
        List<Product> found = query("SELECT id, sku, name, price_cents FROM product WHERE sku = ?", List.of(sku));
        return found.stream().findFirst();
    }

    @Override
    public List<Product> cheaperThan(long cents) {
        return query("SELECT id, sku, name, price_cents FROM product WHERE price_cents < ? ORDER BY price_cents", List.of(cents));
    }

    @Override
    public List<CustomerTotals> totalsByCustomer() {
        String sql = "SELECT customer, COUNT(*), SUM(total_cents) FROM orders GROUP BY customer ORDER BY customer";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<CustomerTotals> totals = new ArrayList<>();
            while (rs.next()) {
                totals.add(new CustomerTotals(rs.getString(1), rs.getInt(2), rs.getLong(3)));
            }
            return totals;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public List<Product> search(String nameContains, Long maxPriceCents) {
        StringBuilder sql = new StringBuilder("SELECT id, sku, name, price_cents FROM product WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (nameContains != null) {
            sql.append(" AND LOWER(name) LIKE ?");
            params.add("%" + nameContains.toLowerCase() + "%");
        }
        if (maxPriceCents != null) {
            sql.append(" AND price_cents <= ?");
            params.add(maxPriceCents);
        }
        return query(sql.append(" ORDER BY sku").toString(), params);
    }

    private List<Product> query(String sql, List<Object> params) {
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(new Product(rs.getLong("id"), rs.getString("sku"), rs.getString("name"), rs.getLong("price_cents")));
                }
                return products;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
