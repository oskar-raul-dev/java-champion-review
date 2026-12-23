package dev.raul.oskar.learning.java.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.persistence.StockLocking.Strategy;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.h2.jdbcx.JdbcConnectionPool;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Cada clase anidada crea su base H2 en memoria con un nombre único: las pruebas no comparten datos. Lo que se prueba
 * de Hibernate se mide contando las sentencias SQL ({@link SqlCounter}), no leyendo logs.
 */
@Timeout(60)
class PersistenceTest {

    private static final BigDecimal PRICE = new BigDecimal("120.00");

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    @Nested
    class Jdbc {

        private JdbcConnectionPool ds;

        @BeforeEach
        void createDatabase() throws SQLException {
            ds = Database.inMemory(unique("jdbc"));
            Database.createJdbcSchema(ds);
            JdbcTransactions.openAccount(ds, 1, 10_000);
            JdbcTransactions.openAccount(ds, 2, 0);
        }

        @AfterEach
        void dispose() {
            ds.dispose();
        }

        @Test
        void aTransferCommitsBothSidesOrNeither() throws SQLException {
            JdbcTransactions.transfer(ds, 1, 2, 2_500);
            assertThat(JdbcTransactions.balance(ds, 1)).isEqualTo(7_500);
            assertThat(JdbcTransactions.balance(ds, 2)).isEqualTo(2_500);

            assertThatThrownBy(() -> JdbcTransactions.transfer(ds, 1, 2, 1_000_000))
                    .isInstanceOf(SQLException.class); // viola el CHECK (balance_cents >= 0)
            assertThat(JdbcTransactions.balance(ds, 2)).isEqualTo(2_500); // el crédito ya hecho se deshizo
            assertThat(JdbcTransactions.balance(ds, 1)).isEqualTo(7_500);
        }

        @Test
        void batchInsertsEveryRow() throws SQLException {
            assertThat(JdbcTransactions.insertBatch(ds, 1_050, 100)).isEqualTo(1_050); // 11 lotes, el último de 50
        }

        @Test
        void readUncommittedSeesDirtyData() throws SQLException {
            var reads = IsolationAnomalies.reads(ds, 1, Connection.TRANSACTION_READ_UNCOMMITTED);
            assertThat(reads.dirtyRead()).isTrue();
        }

        @Test
        void readCommittedAllowsNonRepeatableReadsAndLostUpdates() throws SQLException {
            var reads = IsolationAnomalies.reads(ds, 1, Connection.TRANSACTION_READ_COMMITTED);
            assertThat(reads.dirtyRead()).isFalse();
            assertThat(reads.nonRepeatableRead()).isTrue(); // la misma consulta, dos resultados en una transacción

            var lost = IsolationAnomalies.lostUpdate(ds, 1, Connection.TRANSACTION_READ_COMMITTED);
            assertThat(lost.rejected()).isFalse();
            assertThat(lost.finalBalance()).isEqualTo(10_001 + 10); // dos depósitos de 10, subió 10
        }

        @Test
        void repeatableReadRepeatsAndRejectsTheLostUpdate() throws SQLException {
            var reads = IsolationAnomalies.reads(ds, 1, Connection.TRANSACTION_REPEATABLE_READ);
            assertThat(reads.nonRepeatableRead()).isFalse();

            var lost = IsolationAnomalies.lostUpdate(ds, 1, Connection.TRANSACTION_REPEATABLE_READ);
            assertThat(lost.rejectedWithSqlState()).isEqualTo("40001"); // serialization failure: reintentar
            assertThat(lost.finalBalance()).isEqualTo(10_001 + 10);
        }
    }

    @Nested
    class Locking {

        private JdbcConnectionPool ds;

        @BeforeEach
        void createDatabase() {
            ds = Database.inMemory(unique("locking"));
            Database.createJdbcSchema(ds);
            StockLocking.addStock(ds, "CAF-0001", 20);
        }

        @AfterEach
        void dispose() {
            ds.dispose();
        }

        /** 8 hilos intentan reservar 1 unidad 10 veces cada uno sobre 20 unidades; devuelve las reservas logradas. */
        private int reserveConcurrently(Strategy strategy) throws Exception {
            ExecutorService pool = Executors.newFixedThreadPool(8);
            CountDownLatch start = new CountDownLatch(1);
            AtomicInteger reserved = new AtomicInteger();
            try {
                List<Callable<Void>> tasks = java.util.Collections.nCopies(8, () -> {
                    start.await();
                    for (int i = 0; i < 10; i++) {
                        if (StockLocking.reserve(ds, "CAF-0001", 1, strategy)) {
                            reserved.incrementAndGet();
                        }
                    }
                    return null;
                });
                List<Future<Void>> futures = tasks.stream().map(pool::submit).toList();
                start.countDown();
                for (Future<Void> f : futures) {
                    f.get();
                }
            } finally {
                pool.shutdownNow();
            }
            return reserved.get();
        }

        @Test
        void readThenWriteOversells() throws Exception {
            boolean oversold = false;
            for (int round = 0; round < 10 && !oversold; round++) {
                Database.execute(ds, "UPDATE stock SET available = 20, version = 0");
                oversold = reserveConcurrently(Strategy.NAIVE) > 20; // más reservas que unidades
            }
            assertThat(oversold).isTrue();
        }

        @ParameterizedTest
        @EnumSource(value = Strategy.class, names = {"ATOMIC_UPDATE", "OPTIMISTIC", "PESSIMISTIC"})
        void theSafeStrategiesNeverOversell(Strategy strategy) throws Exception {
            assertThat(reserveConcurrently(strategy)).isEqualTo(20);
            assertThat(StockLocking.available(ds, "CAF-0001")).isZero();
        }
    }

    @Nested
    class Hibernate {

        private Jpa.Unit unit;

        @BeforeEach
        void start() {
            unit = Jpa.start(unique("hibernate"));
        }

        @AfterEach
        void close() {
            unit.close();
        }

        private void placeOrders(int n) {
            Jpa.inTransaction(unit.emf(), em -> {
                for (int i = 0; i < n; i++) {
                    em.persist(new ShopOrder("cliente-" + i).addLine("CAF-0001", 2, PRICE).addLine("TAZ-0001", 1, PRICE));
                }
                return null;
            });
            unit.sql().reset();
        }

        @Test
        void dirtyCheckingUpdatesWithoutCallingSave() {
            placeOrders(1);
            Jpa.inTransaction(unit.emf(), em -> {
                ShopOrder order = em.createQuery("select o from ShopOrder o", ShopOrder.class).getSingleResult();
                order.setStatus(ShopOrder.Status.PAID); // ni save ni merge: la entidad está gestionada
                return null;
            });
            assertThat(unit.sql().count("update")).isEqualTo(1);
            ShopOrder.Status status = Jpa.inTransaction(unit.emf(),
                    em -> em.createQuery("select o.status from ShopOrder o", ShopOrder.Status.class).getSingleResult());
            assertThat(status).isEqualTo(ShopOrder.Status.PAID);
        }

        @Test
        void sequenceDefersTheInsertButIdentityCannot() {
            Jpa.inTransaction(unit.emf(), em -> {
                unit.sql().reset();
                ShopOrder order = new ShopOrder("ana");
                em.persist(order);
                assertThat(order.getId()).isNotNull();             // la secuencia ya dio el id...
                assertThat(unit.sql().count("insert")).isZero();  // ...pero el INSERT espera al flush

                AuditEntry entry = new AuditEntry("alta");
                em.persist(entry);
                assertThat(entry.getId()).isNotNull();
                // IDENTITY: para saber el id hay que insertar ya; antes, Hibernate vacía el INSERT pendiente del pedido
                assertThat(unit.sql().statements()).anyMatch(sql -> sql.startsWith("insert into AuditEntry"));
                assertThat(unit.sql().count("insert")).isEqualTo(2);
                return null;
            });
            assertThat(unit.sql().count("insert")).isEqualTo(2); // el commit ya no tenía nada que insertar
        }

        @Test
        void thePersistenceContextIsAnIdentityMap() {
            placeOrders(1);
            Jpa.inTransaction(unit.emf(), em -> {
                Long id = em.createQuery("select o.id from ShopOrder o", Long.class).getSingleResult();
                unit.sql().reset();
                ShopOrder first = em.find(ShopOrder.class, id);
                ShopOrder second = em.find(ShopOrder.class, id);
                assertThat(first).isSameAs(second);              // misma instancia dentro del EntityManager
                assertThat(unit.sql().count("select")).isEqualTo(1); // y un solo SELECT
                return null;
            });
        }

        @Test
        void lazyCollectionsCauseNPlusOneQueries() {
            placeOrders(10);
            List<BigDecimal> lazy = Jpa.inTransaction(unit.emf(), OrderQueries::totalsLazy);
            assertThat(unit.sql().count("select")).isEqualTo(1 + 10);

            unit.sql().reset();
            List<BigDecimal> fetched = Jpa.inTransaction(unit.emf(), OrderQueries::totalsJoinFetch);
            assertThat(unit.sql().count("select")).isEqualTo(1);

            unit.sql().reset();
            List<BigDecimal> graph = Jpa.inTransaction(unit.emf(), OrderQueries::totalsEntityGraph);
            assertThat(unit.sql().count("select")).isEqualTo(1);

            assertThat(fetched).isEqualTo(lazy).isEqualTo(graph).allMatch(t -> t.compareTo(new BigDecimal("360")) == 0);
        }

        @Test
        void touchingALazyCollectionAfterTheTransactionFails() {
            placeOrders(1);
            ShopOrder detached = Jpa.inTransaction(unit.emf(),
                    em -> em.createQuery("select o from ShopOrder o", ShopOrder.class).getSingleResult());
            assertThatThrownBy(detached::total).isInstanceOf(LazyInitializationException.class);
        }

        @Test
        void equalsAndHashCodeSurviveThePersist() {
            ShopOrder order = new ShopOrder("ana");
            Set<ShopOrder> set = new HashSet<>();
            set.add(order); // sin id todavía
            Jpa.inTransaction(unit.emf(), em -> {
                em.persist(order); // ahora tiene id
                return null;
            });
            assertThat(set).contains(order); // el hash es constante: el objeto sigue en su cubeta
            assertThat(new ShopOrder("ana")).isNotEqualTo(new ShopOrder("ana")); // sin id, solo es igual a sí mismo
        }

        @Test
        void versionDetectsAConcurrentChange() {
            Jpa.inTransaction(unit.emf(), em -> {
                em.persist(new StockItem("CAF-0001", 10));
                return null;
            });
            try (EntityManager alice = unit.emf().createEntityManager();
                 EntityManager bob = unit.emf().createEntityManager()) {
                alice.getTransaction().begin();
                bob.getTransaction().begin();
                StockItem a = alice.find(StockItem.class, "CAF-0001");
                StockItem b = bob.find(StockItem.class, "CAF-0001");
                a.reserve(3);
                alice.getTransaction().commit(); // version 0 → 1
                b.reserve(3);
                assertThatThrownBy(() -> bob.getTransaction().commit())
                        .isInstanceOf(RollbackException.class)
                        .hasCauseInstanceOf(OptimisticLockException.class); // UPDATE ... WHERE version = 0 tocó 0 filas
            }
            StockItem stock = Jpa.inTransaction(unit.emf(), em -> em.find(StockItem.class, "CAF-0001"));
            assertThat(stock.getAvailable()).isEqualTo(7);
            assertThat(stock.getVersion()).isEqualTo(1);
        }
    }

    @Nested
    class Transactional {

        private Jpa.Unit unit;
        private OrderService service;

        @BeforeEach
        void start() {
            unit = Jpa.start(unique("tx"));
            TxManager tx = new TxManager(unit.emf());
            JpaOrderService impl = new JpaOrderService(tx);
            service = TxProxy.create(OrderService.class, impl, tx);
            impl.setSelf(service);
        }

        @AfterEach
        void close() {
            unit.close();
        }

        @Test
        void theOrderAndItsOutboxEventCommitTogether() {
            long id = service.place("ana", "CAF-0001", 2, PRICE);
            assertThat(id).isPositive();
            assertThat(service.count(ShopOrder.class)).isEqualTo(1);
            assertThat(service.count(OutboxEvent.class)).isEqualTo(1);
        }

        @Test
        void anUncheckedExceptionRollsBack() {
            assertThatThrownBy(() -> service.placeThenFailUnchecked("ana")).isInstanceOf(IllegalStateException.class);
            assertThat(service.count(ShopOrder.class)).isZero();
        }

        @Test
        void aCheckedExceptionCommitsWithSpringsDefaultRules() {
            assertThatThrownBy(() -> service.placeThenFailChecked("ana")).isInstanceOf(IOException.class);
            assertThat(service.count(ShopOrder.class)).isEqualTo(1); // la sorpresa: quedó guardado
        }

        @Test
        void selfInvocationIgnoresRequiresNew() {
            assertThatThrownBy(() -> service.placeAndAuditThroughThis("ana")).isInstanceOf(IllegalStateException.class);
            assertThat(service.count(AuditEntry.class)).isZero(); // la auditoría se deshizo con todo lo demás

            assertThatThrownBy(() -> service.placeAndAuditThroughProxy("ana")).isInstanceOf(IllegalStateException.class);
            assertThat(service.count(AuditEntry.class)).isEqualTo(1); // por el proxy, REQUIRES_NEW sí aplica
            assertThat(service.count(ShopOrder.class)).isZero();
        }

        @Test
        void catchingAConstraintViolationInsideTheTransactionDoesNotSaveIt() {
            assertThatThrownBy(() -> service.payTwiceSwallowingTheError(1, "key-1", PRICE))
                    .isInstanceOf(TxManager.UnexpectedRollbackException.class); // como Spring: el commit no se hizo
            assertThat(service.count(Payment.class)).isZero(); // ni siquiera el primer pago
        }

        @Test
        void plainHibernateRollsBackARollbackOnlyTransactionSilently() {
            try (EntityManager em = unit.emf().createEntityManager()) {
                em.getTransaction().begin();
                em.persist(new Payment(1, "key-3", PRICE));
                em.flush();
                em.persist(new Payment(1, "key-3", PRICE));
                assertThatThrownBy(em::flush).isInstanceOf(jakarta.persistence.PersistenceException.class);
                assertThat(em.getTransaction().getRollbackOnly()).isTrue();
                em.getTransaction().commit(); // no lanza nada (sin transactionCompliance de JPA)...
            }
            assertThat(service.count(Payment.class)).isZero(); // ...y no guardó nada
        }

        @Test
        void anIdempotentPaymentReReadsInANewTransaction() throws Exception {
            long first = service.payIdempotently(1, "key-2", PRICE);
            long second = service.payIdempotently(1, "key-2", PRICE);
            assertThat(second).isEqualTo(first);
            assertThat(service.count(Payment.class)).isEqualTo(1);
        }

        @Test
        void withoutTheProxyThereIsNoTransaction() {
            JpaOrderService raw = new JpaOrderService(new TxManager(unit.emf()));
            assertThatThrownBy(() -> raw.place("ana", "CAF-0001", 1, PRICE))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("No hay transacción");
        }
    }
}
