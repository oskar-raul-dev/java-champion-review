package dev.raul.oskar.learning.java.dataaccess;

import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

/**
 * JDBI 3: SQL a mano, sin la ceremonia de JDBC. Dos estilos: la API fluida ({@code handle.createQuery}) y los
 * <em>SQL Objects</em>, interfaces con {@code @SqlQuery} que JDBI implementa con un proxy dinámico. Los records se
 * mapean por constructor.
 */
public final class JdbiCatalog implements Catalog {

    /** Un SQL Object: JDBI genera la implementación en runtime (un {@code java.lang.reflect.Proxy}). */
    public interface ProductQueries {
        @SqlQuery("SELECT id, sku, name, price_cents FROM product WHERE price_cents < :cents ORDER BY price_cents")
        List<Product> cheaperThan(@Bind("cents") long cents);
    }

    private final Jdbi jdbi;

    public JdbiCatalog(DataSource dataSource) {
        this.jdbi = Jdbi.create(dataSource).installPlugin(new SqlObjectPlugin());
        jdbi.registerRowMapper(Product.class, (rs, ctx) ->
                new Product(rs.getLong("id"), rs.getString("sku"), rs.getString("name"), rs.getLong("price_cents")));
        jdbi.registerRowMapper(CustomerTotals.class, (rs, ctx) ->
                new CustomerTotals(rs.getString("customer"), rs.getInt("orders"), rs.getLong("total")));
    }

    public ProductQueries queries() {
        return jdbi.onDemand(ProductQueries.class);
    }

    @Override
    public Optional<Product> bySku(String sku) {
        return jdbi.withHandle(h -> h.createQuery("SELECT id, sku, name, price_cents FROM product WHERE sku = :sku")
                .bind("sku", sku).mapTo(Product.class).findOne());
    }

    @Override
    public List<Product> cheaperThan(long cents) {
        return queries().cheaperThan(cents);
    }

    @Override
    public List<CustomerTotals> totalsByCustomer() {
        return jdbi.withHandle(h -> h.createQuery("SELECT customer, COUNT(*) AS orders, SUM(total_cents) AS total "
                + "FROM orders GROUP BY customer ORDER BY customer").mapTo(CustomerTotals.class).list());
    }

    @Override
    public List<Product> search(String nameContains, Long maxPriceCents) {
        // SQL dinámico con las plantillas de JDBI: <if> no existe; se arma el texto y se ligan los valores
        String sql = "SELECT id, sku, name, price_cents FROM product WHERE 1 = 1"
                + (nameContains != null ? " AND LOWER(name) LIKE :name" : "")
                + (maxPriceCents != null ? " AND price_cents <= :max" : "")
                + " ORDER BY sku";
        return jdbi.withHandle(h -> {
            var query = h.createQuery(sql);
            if (nameContains != null) {
                query.bind("name", "%" + nameContains.toLowerCase() + "%");
            }
            if (maxPriceCents != null) {
                query.bind("max", maxPriceCents);
            }
            return query.mapTo(Product.class).list();
        });
    }
}
