package dev.raul.oskar.learning.java.dataaccess;

import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

/**
 * MyBatis (el sucesor de iBatis): el SQL vive en el mapper (anotaciones aquí; XML en proyectos grandes) y MyBatis
 * mapea el resultado. El SQL dinámico usa {@code <script>} con {@code <where>} e {@code <if>}. El mapper es una
 * interfaz que MyBatis implementa con un proxy ({@code MapperProxy}).
 */
public final class MyBatisCatalog implements Catalog {

    /** El mapper: SQL en anotaciones, records mapeados por constructor. */
    public interface ProductMapper {
        @Select("SELECT id, sku, name, price_cents FROM product WHERE sku = #{sku}")
        @ConstructorArgs({@Arg(column = "id", javaType = long.class), @Arg(column = "sku", javaType = String.class),
                @Arg(column = "name", javaType = String.class), @Arg(column = "price_cents", javaType = long.class)})
        Product bySku(@Param("sku") String sku);

        @Select("SELECT id, sku, name, price_cents FROM product WHERE price_cents < #{cents} ORDER BY price_cents")
        @ConstructorArgs({@Arg(column = "id", javaType = long.class), @Arg(column = "sku", javaType = String.class),
                @Arg(column = "name", javaType = String.class), @Arg(column = "price_cents", javaType = long.class)})
        List<Product> cheaperThan(@Param("cents") long cents);

        @Select("SELECT customer, COUNT(*) AS orders, SUM(total_cents) AS total FROM orders GROUP BY customer ORDER BY customer")
        @ConstructorArgs({@Arg(column = "customer", javaType = String.class), @Arg(column = "orders", javaType = int.class),
                @Arg(column = "total", javaType = long.class)})
        List<CustomerTotals> totals();

        @Select({"<script>",
            "SELECT id, sku, name, price_cents FROM product",
            "<where>",
            "  <if test='name != null'>AND LOWER(name) LIKE #{name}</if>",
            "  <if test='max != null'>AND price_cents &lt;= #{max}</if>",
            "</where>",
            "ORDER BY sku",
            "</script>"})
        @ConstructorArgs({@Arg(column = "id", javaType = long.class), @Arg(column = "sku", javaType = String.class),
                @Arg(column = "name", javaType = String.class), @Arg(column = "price_cents", javaType = long.class)})
        List<Product> search(@Param("name") String name, @Param("max") Long max);
    }

    private final SqlSessionFactory sessions;

    public MyBatisCatalog(DataSource dataSource) {
        Configuration configuration = new Configuration(new Environment("tienda", new JdbcTransactionFactory(), dataSource));
        configuration.addMapper(ProductMapper.class);
        this.sessions = new SqlSessionFactoryBuilder().build(configuration);
    }

    public SqlSessionFactory sessions() {
        return sessions;
    }

    private <T> T inSession(java.util.function.Function<ProductMapper, T> work) {
        try (SqlSession session = sessions.openSession()) {
            return work.apply(session.getMapper(ProductMapper.class));
        }
    }

    @Override
    public Optional<Product> bySku(String sku) {
        return Optional.ofNullable(inSession(m -> m.bySku(sku)));
    }

    @Override
    public List<Product> cheaperThan(long cents) {
        return inSession(m -> m.cheaperThan(cents));
    }

    @Override
    public List<CustomerTotals> totalsByCustomer() {
        return inSession(ProductMapper::totals);
    }

    @Override
    public List<Product> search(String nameContains, Long maxPriceCents) {
        String like = nameContains == null ? null : "%" + nameContains.toLowerCase() + "%";
        return inSession(m -> m.search(like, maxPriceCents));
    }
}
