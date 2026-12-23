package dev.raul.oskar.learning.java.peaa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PeaaTest {

    private Db db;
    private ProductGateway gateway;

    @BeforeEach
    void open() throws SQLException {
        db = new Db("peaa-" + UUID.randomUUID());
        gateway = new ProductGateway(db);
    }

    @AfterEach
    void close() throws SQLException {
        db.close();
    }

    @Test
    void aTransactionScriptIsOneProcedurePerUseCase() throws SQLException {
        long id = gateway.insert("CAF-0001", 10_000);
        gateway.insert("TAZ-0001", 5_000);
        assertThat(TransactionScript.applyDiscount(db, 10)).isEqualTo(2);
        assertThat(gateway.find(id)).get().extracting(ProductGateway.ProductRow::priceCents).isEqualTo(9_000L);
    }

    @Test
    void activeRecordSavesItselfWithItsRulesAndSqlTogether() throws SQLException {
        ActiveProduct p = new ActiveProduct(db, "CAF-0001", 10_000);
        p.save();
        ActiveProduct loaded = ActiveProduct.find(db, p.id());
        loaded.raisePrice(10);
        loaded.save();
        assertThat(ActiveProduct.find(db, p.id()).priceCents()).isEqualTo(11_000);
    }

    @Test
    void theIdentityMapReturnsTheSameInstanceWithOneQuery() throws SQLException {
        long id = gateway.insert("CAF-0001", 12_000);
        ProductMapper mapper = new ProductMapper(db);
        db.resetQueries();
        Product a = mapper.find(id).orElseThrow();
        Product b = mapper.find(id).orElseThrow();
        assertThat(a).isSameAs(b);
        assertThat(db.queries()).isEqualTo(1);
        assertThat(new ProductMapper(db).find(id).orElseThrow()).isNotSameAs(a); // otra sesión, otro mapa
    }

    @Test
    void theDomainModelEnforcesItsRulesWithoutSql() {
        Product p = new Product(1L, "CAF-0001", Money.mxn(10_000), 0);
        p.discount(20);
        assertThat(p.price()).isEqualTo(Money.mxn(8_000)); // Value Object: igual por contenido
        assertThatIllegalArgumentException().isThrownBy(() -> p.discount(80));
    }

    @Test
    void theUnitOfWorkWritesEverythingInOneTransaction() throws SQLException {
        long id = gateway.insert("CAF-0001", 10_000);
        ProductMapper mapper = new ProductMapper(db);
        Product existing = mapper.find(id).orElseThrow();
        UnitOfWork uow = new UnitOfWork(db, mapper);
        uow.registerNew(new Product(null, "TAZ-0001", Money.mxn(5_000), 0));
        existing.discount(10);
        uow.registerDirty(existing);
        db.resetQueries();
        uow.commit();
        assertThat(db.queries()).isEqualTo(2); // un insert y un update, al final
        assertThat(gateway.find(id)).get().extracting(ProductGateway.ProductRow::priceCents).isEqualTo(9_000L);
    }

    @Test
    void aVersionConflictRollsBackTheWholeUnitOfWork() throws SQLException {
        long id = gateway.insert("CAF-0001", 10_000);
        ProductMapper mapper = new ProductMapper(db);
        Product stale = mapper.find(id).orElseThrow();
        assertThat(gateway.updatePrice(id, 11_000, 0)).isTrue(); // otro usuario ganó: version 0 → 1

        UnitOfWork uow = new UnitOfWork(db, mapper);
        uow.registerNew(new Product(null, "TAZ-0001", Money.mxn(5_000), 0));
        stale.discount(10);
        uow.registerDirty(stale);
        assertThatThrownBy(uow::commit).isInstanceOf(SQLException.class).hasMessageContaining("conflicto de versión");
        try (Statement s = db.connection().createStatement(); var rs = s.executeQuery("SELECT COUNT(*) FROM product")) {
            rs.next();
            assertThat(rs.getInt(1)).isEqualTo(1); // el insert de TAZ-0001 también se deshizo
        }
    }

    @Test
    void activeRecordAlsoDetectsTheConflict() throws SQLException {
        ActiveProduct p = new ActiveProduct(db, "CAF-0001", 10_000);
        p.save();
        ActiveProduct mine = ActiveProduct.find(db, p.id());
        ActiveProduct theirs = ActiveProduct.find(db, p.id());
        theirs.raisePrice(5);
        theirs.save();
        mine.raisePrice(10);
        assertThatIllegalStateException().isThrownBy(mine::save).withMessageContaining("otro usuario");
    }

    @Test
    void lazyLoadingQueriesOnFirstUseAndCausesNPlusOne() throws SQLException {
        try (Statement s = db.connection().createStatement()) {
            for (int order = 1; order <= 5; order++) {
                s.execute("INSERT INTO order_line (order_id, sku, quantity) VALUES (" + order + ", 'CAF-0001', 2)");
            }
        }
        db.resetQueries();
        var orders = java.util.stream.LongStream.rangeClosed(1, 5).mapToObj(id -> LazyLines.load(db, id)).toList();
        assertThat(db.queries()).isZero();                             // cargar los pedidos no consultó las líneas
        orders.forEach(o -> assertThat(o.lines()).hasSize(1));
        assertThat(db.queries()).isEqualTo(5);                         // N consultas: una por pedido
        orders.get(0).lines();
        assertThat(db.queries()).isEqualTo(5);                         // la segunda vez, del value holder
    }

    @Test
    void aSpecialCaseReplacesNullChecks() {
        Customers customers = new Customers(Map.of("ana@example.com", new Customers.Known("Ana", true)));
        assertThat(customers.find("ana@example.com").discountPercent()).isEqualTo(10);
        Customers.Customer nobody = customers.find("nadie@example.com");
        assertThat(nobody).isSameAs(Customers.Unknown.INSTANCE);
        assertThat(nobody.greeting()).isEqualTo("Hola");
        assertThat(nobody.discountPercent()).isZero();
    }
}
