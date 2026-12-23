package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.h2.jdbcx.JdbcConnectionPool;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.jpa.HibernatePersistenceConfiguration;
import org.hibernate.tool.schema.Action;

/**
 * Arranca JPA sin {@code persistence.xml} ni Spring, con la API de Jakarta Persistence 3.2
 * ({@code PersistenceConfiguration}; aquí su variante de Hibernate). Una "unidad" es la base H2, la fábrica de
 * {@link EntityManager} y el contador de SQL.
 */
public final class Jpa {

    // Hibernate registra por JUL (vía jboss-logging); solo los avisos. Referencia fuerte: si no, el logger se recolecta
    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");

    static {
        HIBERNATE_LOG.setLevel(Level.WARNING);
    }

    /** Lo que necesita una prueba: la fábrica, el contador de SQL y el pool (para cerrar todo junto). */
    public record Unit(EntityManagerFactory emf, SqlCounter sql, JdbcConnectionPool pool) implements AutoCloseable {

        @Override
        public void close() {
            emf.close();
            pool.dispose();
        }
    }

    private Jpa() {
    }

    public static Unit start(String databaseName) {
        JdbcConnectionPool pool = Database.inMemory(databaseName);
        SqlCounter sql = new SqlCounter();
        EntityManagerFactory emf = new HibernatePersistenceConfiguration("shop")
                .managedClasses(ShopOrder.class, OrderLine.class, StockItem.class, Payment.class, AuditEntry.class,
                        OutboxEvent.class)
                .property(AvailableSettings.JAKARTA_NON_JTA_DATASOURCE, pool)
                .schemaToolingAction(Action.CREATE_DROP)
                .statementInspector(sql)
                .createEntityManagerFactory();
        return new Unit(emf, sql, pool);
    }

    /**
     * Lo mínimo que hace un {@code @Transactional}: abrir un {@link EntityManager}, empezar, ejecutar, confirmar o
     * deshacer, y cerrar. {@link TxManager} agrega propagación y reglas de rollback.
     */
    public static <T> T inTransaction(EntityManagerFactory emf, Function<EntityManager, T> work) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                T result = work.apply(em);
                tx.commit(); // flush: aquí salen los INSERT y UPDATE pendientes
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}
