package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.concurrent.Callable;

/**
 * Lo que hace el {@code TransactionManager} de Spring, reducido a lo esencial:
 *
 * <ul>
 *   <li>La transacción vive en un {@link ThreadLocal}: el código de negocio pide {@link #em()} y obtiene la del hilo.
 *       Por eso una transacción no cruza a otro hilo ({@code @Async}, un {@code CompletableFuture}).</li>
 *   <li>{@code REQUIRED}: si ya hay una, se une; {@code REQUIRES_NEW}: suspende la de afuera y abre otra.</li>
 *   <li>Reglas de rollback de Spring: una {@link RuntimeException} o un {@link Error} deshacen; una excepción
 *       <em>checked</em> <strong>confirma</strong> (sorpresa clásica: {@code rollbackFor = Exception.class}).</li>
 *   <li>Si algo marca la transacción <em>rollback-only</em> (un método unido que falla, o una violación de
 *       restricción en el flush), el commit final la deshace y lanza {@link UnexpectedRollbackException}, como
 *       Spring. Hibernate solo, sin cumplimiento estricto de JPA, la deshace <strong>en silencio</strong>: el
 *       llamador cree que se guardó.</li>
 * </ul>
 */
public final class TxManager {

    /** El commit no se hizo porque la transacción estaba marcada rollback-only (el nombre es el de Spring). */
    public static final class UnexpectedRollbackException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        UnexpectedRollbackException(String message) {
            super(message);
        }
    }

    private final EntityManagerFactory emf;
    private final ThreadLocal<EntityManager> current = new ThreadLocal<>();

    public TxManager(EntityManagerFactory emf) {
        this.emf = emf;
    }

    /** El {@link EntityManager} de la transacción de este hilo. */
    public EntityManager em() {
        EntityManager em = current.get();
        if (em == null) {
            throw new IllegalStateException("No hay transacción en este hilo: ¿se llamó sin pasar por el proxy?");
        }
        return em;
    }

    public boolean active() {
        return current.get() != null;
    }

    public <T> T execute(boolean requiresNew, Callable<T> work) throws Exception {
        EntityManager outer = current.get();
        if (outer != null && !requiresNew) {
            return joinExisting(outer, work);
        }
        try (EntityManager em = emf.createEntityManager()) {
            current.set(em);
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                T result = work.call();
                if (tx.getRollbackOnly()) {
                    tx.rollback();
                    throw new UnexpectedRollbackException("La transacción estaba marcada rollback-only: no se guardó nada");
                }
                tx.commit();
                return result;
            } catch (RuntimeException | Error e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            } catch (Exception checked) {
                tx.commit(); // la regla por defecto de Spring: las checked no deshacen
                throw checked;
            }
        } finally {
            if (outer != null) {
                current.set(outer); // reanuda la transacción suspendida
            } else {
                current.remove();
            }
        }
    }

    private static <T> T joinExisting(EntityManager outer, Callable<T> work) throws Exception {
        try {
            return work.call();
        } catch (RuntimeException | Error e) {
            outer.getTransaction().setRollbackOnly(); // el de afuera ya no puede confirmar
            throw e;
        }
    }
}
