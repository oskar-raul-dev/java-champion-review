package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import java.io.IOException;
import java.math.BigDecimal;

/** La implementación de {@link OrderService}: usa el {@link EntityManager} de la transacción del hilo. */
public final class JpaOrderService implements OrderService {

    private final TxManager tx;
    private OrderService self; // el proxy, para las llamadas internas que sí deben pasar por él

    public JpaOrderService(TxManager tx) {
        this.tx = tx;
    }

    /** Lo que Spring resuelve inyectando el propio bean (o con {@code AopContext.currentProxy()}). */
    public void setSelf(OrderService proxy) {
        this.self = proxy;
    }

    @Override
    @Tx
    public long place(String customer, String sku, int quantity, BigDecimal unitPrice) {
        EntityManager em = tx.em();
        ShopOrder order = new ShopOrder(customer).addLine(sku, quantity, unitPrice);
        em.persist(order);
        em.persist(new OutboxEvent(order.getId(), "OrderPlaced")); // el id ya existe: SEQUENCE lo asignó en el persist
        return order.getId();
    }

    @Override
    @Tx
    public long placeThenFailUnchecked(String customer) {
        tx.em().persist(new ShopOrder(customer));
        throw new IllegalStateException("falla después de guardar");
    }

    @Override
    @Tx
    public long placeThenFailChecked(String customer) throws Exception {
        tx.em().persist(new ShopOrder(customer));
        throw new IOException("falla checked después de guardar");
    }

    @Override
    @Tx
    public void placeAndAuditThroughThis(String customer) {
        tx.em().persist(new ShopOrder(customer));
        this.audit("pedido de " + customer); // no pasa por el proxy: corre en la misma transacción
        throw new IllegalStateException("falla al final");
    }

    @Override
    @Tx
    public void placeAndAuditThroughProxy(String customer) {
        tx.em().persist(new ShopOrder(customer));
        self.audit("pedido de " + customer); // pasa por el proxy: REQUIRES_NEW abre y confirma su transacción
        throw new IllegalStateException("falla al final");
    }

    @Override
    @Tx(requiresNew = true)
    public void audit(String message) {
        tx.em().persist(new AuditEntry(message));
    }

    @Override
    @Tx
    public String payTwiceSwallowingTheError(long orderId, String idempotencyKey, BigDecimal amount) {
        EntityManager em = tx.em();
        em.persist(new Payment(orderId, idempotencyKey, amount));
        em.flush();
        try {
            em.persist(new Payment(orderId, idempotencyKey, amount));
            em.flush(); // viola el UNIQUE: la transacción queda marcada rollback-only
            return "cobrado dos veces";
        } catch (PersistenceException e) {
            return "duplicado ignorado"; // atraparla aquí no sirve: la transacción ya es rollback-only
        }
    }

    @Override
    public long payIdempotently(long orderId, String idempotencyKey, BigDecimal amount) throws Exception {
        try {
            return tx.execute(true, () -> {
                Payment payment = new Payment(orderId, idempotencyKey, amount);
                tx.em().persist(payment);
                tx.em().flush();
                return payment.getId();
            });
        } catch (PersistenceException duplicate) {
            // La transacción anterior ya se deshizo; en una nueva se lee el pago que ganó
            return tx.execute(true, () -> tx.em()
                    .createQuery("select p.id from Payment p where p.idempotencyKey = :key", Long.class)
                    .setParameter("key", idempotencyKey)
                    .getSingleResult());
        }
    }

    @Override
    @Tx
    public long count(Class<?> entity) {
        return tx.em().createQuery("select count(e) from " + entity.getSimpleName() + " e", Long.class).getSingleResult();
    }
}
