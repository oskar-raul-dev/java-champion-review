package dev.raul.oskar.learning.java.dataaccess;

import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.table;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record4;
import org.jooq.SQLDialect;
import org.jooq.Table;
import org.jooq.impl.DSL;

/**
 * jOOQ: el SQL se escribe como código Java y jOOQ lo traduce al dialecto de la base. Aquí sin generar clases desde el
 * esquema (lo normal en un proyecto es generarlas, y entonces una columna renombrada rompe la compilación): las tablas
 * y columnas se declaran a mano con su tipo. El SQL dinámico es componer {@code Condition}s.
 */
public final class JooqCatalog implements Catalog {

    static {
        System.setProperty("org.jooq.no-logo", "true"); // jOOQ imprime un logotipo la primera vez si no
        System.setProperty("org.jooq.no-tips", "true");
    }

    public static final Table<?> PRODUCT = table("product");
    public static final Field<Long> ID = field("id", Long.class);
    public static final Field<String> SKU = field("sku", String.class);
    public static final Field<String> NAME = field("name", String.class);
    public static final Field<Long> PRICE = field("price_cents", Long.class);
    public static final Table<?> ORDERS = table("orders");
    public static final Field<String> CUSTOMER = field("customer", String.class);
    public static final Field<Long> TOTAL = field("total_cents", Long.class);

    private final DSLContext db;

    public JooqCatalog(DataSource dataSource) {
        this.db = DSL.using(dataSource, SQLDialect.H2);
    }

    public DSLContext db() {
        return db;
    }

    @Override
    public Optional<Product> bySku(String sku) {
        return db.select(ID, SKU, NAME, PRICE).from(PRODUCT).where(SKU.eq(sku)).fetchOptional(JooqCatalog::product);
    }

    @Override
    public List<Product> cheaperThan(long cents) {
        return db.select(ID, SKU, NAME, PRICE).from(PRODUCT).where(PRICE.lt(cents)).orderBy(PRICE).fetch(JooqCatalog::product);
    }

    @Override
    public List<CustomerTotals> totalsByCustomer() {
        Field<BigDecimal> total = sum(TOTAL);
        return db.select(CUSTOMER, count(), total).from(ORDERS).groupBy(CUSTOMER).orderBy(CUSTOMER)
                .fetch(r -> new CustomerTotals(r.value1(), r.value2(), r.value3().longValue()));
    }

    @Override
    public List<Product> search(String nameContains, Long maxPriceCents) {
        Condition where = noCondition(); // se compone: sin "WHERE 1 = 1"
        if (nameContains != null) {
            where = where.and(lower(NAME).contains(nameContains.toLowerCase()));
        }
        if (maxPriceCents != null) {
            where = where.and(PRICE.le(maxPriceCents));
        }
        return db.select(ID, SKU, NAME, PRICE).from(PRODUCT).where(where).orderBy(SKU).fetch(JooqCatalog::product);
    }

    private static Product product(Record4<Long, String, String, Long> r) {
        return new Product(r.value1(), r.value2(), r.value3(), r.value4());
    }
}
