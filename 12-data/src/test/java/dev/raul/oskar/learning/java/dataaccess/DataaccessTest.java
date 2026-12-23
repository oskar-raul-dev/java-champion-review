package dev.raul.oskar.learning.java.dataaccess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.zaxxer.hikari.HikariDataSource;
import dev.raul.oskar.learning.java.dataaccess.Catalog.CustomerTotals;
import dev.raul.oskar.learning.java.dataaccess.Catalog.Product;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLTransientConnectionException;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.exception.FlywayValidateException;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DataaccessTest {

    private HikariDataSource pool;

    @BeforeAll
    void migrate() {
        pool = Databases.pool("dataaccess-" + UUID.randomUUID(), 4);
        assertThat(Databases.migrate(pool)).isEqualTo(2);
    }

    @AfterAll
    void close() {
        pool.close();
    }

    Stream<Arguments> catalogs() {
        List<Function<DataSource, Catalog>> factories = List.of(JdbcCatalog::new, JdbiCatalog::new, MyBatisCatalog::new, JooqCatalog::new);
        return factories.stream().map(f -> {
            Catalog c = f.apply(pool);
            return Arguments.of(c.getClass().getSimpleName(), c);
        });
    }

    /** La misma prueba de contrato para las cuatro: el resultado no depende de la librería. */
    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class SameAnswers {

        Stream<Arguments> catalogs() {
            return DataaccessTest.this.catalogs();
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("catalogs")
        void lookupsAndRanges(String name, Catalog catalog) {
            assertThat(catalog.bySku("TAZ-0001")).get().extracting(Product::name).isEqualTo("Taza de barro");
            assertThat(catalog.bySku("NADA-0001")).isEmpty();
            assertThat(catalog.cheaperThan(20_000)).extracting(Product::sku).containsExactly("TAZ-0001", "CAF-0001");
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("catalogs")
        void groupBy(String name, Catalog catalog) {
            assertThat(catalog.totalsByCustomer()).containsExactly(new CustomerTotals("ana", 2, 44_500), new CustomerTotals("luis", 1, 45_000));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("catalogs")
        void dynamicSql(String name, Catalog catalog) {
            assertThat(catalog.search(null, null)).hasSize(4);
            assertThat(catalog.search("café", null)).extracting(Product::sku).containsExactly("CAF-0001", "CAF-0002");
            assertThat(catalog.search(null, 10_000L)).extracting(Product::sku).containsExactly("TAZ-0001");
            assertThat(catalog.search("café", 15_000L)).extracting(Product::sku).containsExactly("CAF-0001");
            assertThat(catalog.search("100%", null)).isEmpty(); // un comodín en la entrada
        }
    }

    /** Lo que cambia es el SQL que se escribe o se genera. */
    @Nested
    class TheSqlEachOneSends {

        private String sqlOf(Function<DataSource, Catalog> factory) {
            List<String> log = Databases.newLog();
            factory.apply(Databases.recording(pool, log)).search("café", null);
            return log.getLast();
        }

        @Test
        void jdbcAndJdbiConcatenateMyBatisUsesWhereAndIf() {
            assertThat(sqlOf(JdbcCatalog::new)).isEqualTo("SELECT id, sku, name, price_cents FROM product WHERE 1 = 1 AND LOWER(name) LIKE ? ORDER BY sku");
            assertThat(sqlOf(MyBatisCatalog::new)).isEqualTo("SELECT id, sku, name, price_cents FROM product WHERE LOWER(name) LIKE ? ORDER BY sku");
        }

        @Test
        void jooqEscapesWildcardsAndRendersPerDialect() {
            assertThat(sqlOf(JooqCatalog::new)).contains("escape '!'").doesNotContain("1 = 1"); // contains() escapa % y _
            var query = DSL.select(JooqCatalog.SKU).from(JooqCatalog.PRODUCT).orderBy(JooqCatalog.PRICE).limit(2);
            // la misma consulta, escrita como la quiere cada base (render deja "?"; renderInlined pone los valores)
            assertThat(DSL.using(SQLDialect.H2).render(query)).endsWith("fetch next ? rows only");
            assertThat(DSL.using(SQLDialect.MYSQL).renderInlined(query)).endsWith("limit 2");
            assertThat(DSL.using(SQLDialect.SQLITE).renderInlined(query)).endsWith("limit 2");
            assertThat(DSL.using(SQLDialect.POSTGRES).renderInlined(query)).endsWith("fetch next 2 rows only");
        }

        @Test
        void sqlObjectsAndMappersAreDynamicProxies() {
            assertThat(Proxy.isProxyClass(new JdbiCatalog(pool).queries().getClass())).isTrue();
            try (var session = new MyBatisCatalog(pool).sessions().openSession()) {
                Object mapper = session.getMapper(MyBatisCatalog.ProductMapper.class);
                assertThat(Proxy.isProxyClass(mapper.getClass())).isTrue();
                assertThat(Proxy.getInvocationHandler(mapper).getClass().getSimpleName()).isEqualTo("MapperProxy");
            }
        }
    }

    @Nested
    class PoolAndMigrations {

        @Test
        void aFullPoolMakesTheNextCallerWaitThenFail() throws Exception {
            try (HikariDataSource small = Databases.pool("pequeno-" + UUID.randomUUID(), 2);
                 Connection a = small.getConnection(); Connection b = small.getConnection()) {
                assertThat(small.getHikariPoolMXBean().getActiveConnections()).isEqualTo(2);
                long start = System.nanoTime();
                assertThatThrownBy(small::getConnection).isInstanceOf(SQLTransientConnectionException.class)
                        .hasMessageContaining("Connection is not available, request timed out after");
                assertThat((System.nanoTime() - start) / 1_000_000).isGreaterThanOrEqualTo(240); // connectionTimeout = 250 ms
                assertThat(a.isValid(1) && b.isValid(1)).isTrue();
            }
        }

        @Test
        void flywayRecordsEachMigrationAndRefusesAnEditedOne(@TempDir Path dir) throws Exception {
            Path migrations = Files.createDirectories(dir.resolve("db"));
            Files.writeString(migrations.resolve("V1__stock.sql"), "CREATE TABLE stock (sku VARCHAR(8), qty INT);");
            try (HikariDataSource db = Databases.pool("flyway-" + UUID.randomUUID(), 2)) {
                Flyway flyway = Flyway.configure().dataSource(db).locations("filesystem:" + migrations).load();
                assertThat(flyway.migrate().migrationsExecuted).isEqualTo(1);
                assertThat(flyway.migrate().migrationsExecuted).isZero(); // ya aplicada: no se repite
                assertThat(flyway.info().applied()).extracting(i -> i.getVersion().getVersion()).containsExactly("1");

                Files.writeString(migrations.resolve("V1__stock.sql"), "CREATE TABLE stock (sku VARCHAR(8), qty BIGINT);");
                Flyway edited = Flyway.configure().dataSource(db).locations("filesystem:" + migrations).load();
                assertThatThrownBy(edited::validate).isInstanceOf(FlywayValidateException.class)
                        .hasMessageContaining("checksum mismatch"); // nunca se edita una migración aplicada
            }
        }

        @Test
        void theLessonSchemaHasTwoAppliedMigrations() {
            var applied = Flyway.configure().dataSource(pool).load().info().applied();
            assertThat(applied).extracting(i -> i.getDescription()).containsExactly("catalog", "orders");
        }
    }
}
