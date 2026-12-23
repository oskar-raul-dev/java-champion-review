package dev.raul.oskar.learning.java.persistence;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import org.h2.jdbcx.JdbcConnectionPool;

/**
 * Recorrido de la lección {@code persistence}: una transferencia con JDBC, el lost update de READ COMMITTED, el N+1
 * con su arreglo y el {@code @Transactional} casero ignorado por una llamada {@code this.audit()}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        try (var jdbc = new AutoClosePool(Database.inMemory("main-jdbc"))) {
            Database.createJdbcSchema(jdbc.pool());
            JdbcTransactions.openAccount(jdbc.pool(), 1, 10_000);
            JdbcTransactions.openAccount(jdbc.pool(), 2, 0);
            try {
                JdbcTransactions.transfer(jdbc.pool(), 1, 2, 50_000);
            } catch (java.sql.SQLException e) {
                System.out.println("Transferencia rechazada, rollback: saldos " + JdbcTransactions.balance(jdbc.pool(), 1)
                        + " y " + JdbcTransactions.balance(jdbc.pool(), 2));
            }
            var lost = IsolationAnomalies.lostUpdate(jdbc.pool(), 1, Connection.TRANSACTION_READ_COMMITTED);
            System.out.println("Dos depósitos de 10 con READ COMMITTED: saldo final " + lost.finalBalance()
                    + " (debería ser 10,020)");
        }

        try (Jpa.Unit unit = Jpa.start("main-jpa")) {
            Jpa.inTransaction(unit.emf(), em -> {
                for (int i = 0; i < 10; i++) {
                    em.persist(new ShopOrder("cliente-" + i).addLine("CAF-0001", 2, new BigDecimal("120.00")));
                }
                return null;
            });
            unit.sql().reset();
            List<BigDecimal> totals = Jpa.inTransaction(unit.emf(), OrderQueries::totalsLazy);
            System.out.println("\n" + totals.size() + " pedidos con LAZY: " + unit.sql().count("select") + " SELECT (N+1)");
            unit.sql().reset();
            Jpa.inTransaction(unit.emf(), OrderQueries::totalsJoinFetch);
            System.out.println("Con join fetch: " + unit.sql().count("select") + " SELECT");

            TxManager tx = new TxManager(unit.emf());
            JpaOrderService impl = new JpaOrderService(tx);
            OrderService service = TxProxy.create(OrderService.class, impl, tx);
            impl.setSelf(service);
            try {
                service.placeAndAuditThroughThis("ana");
            } catch (IllegalStateException expected) {
                System.out.println("\nthis.audit() en REQUIRES_NEW: auditorías guardadas = " + service.count(AuditEntry.class));
            }
            try {
                service.placeAndAuditThroughProxy("ana");
            } catch (IllegalStateException expected) {
                System.out.println("self.audit() por el proxy: auditorías guardadas = " + service.count(AuditEntry.class));
            }
        }
    }

    /** El pool de H2 no es {@link AutoCloseable}; esto lo cierra al final del try. */
    private record AutoClosePool(JdbcConnectionPool pool) implements AutoCloseable {
        @Override
        public void close() {
            pool.dispose();
        }
    }
}
