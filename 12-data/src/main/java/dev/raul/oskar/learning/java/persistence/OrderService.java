package dev.raul.oskar.learning.java.persistence;

import java.math.BigDecimal;

/**
 * El servicio de pedidos, detrás de una interfaz para que {@link TxProxy} pueda envolverlo. Cada método muestra una
 * regla de {@code @Transactional}; la implementación está en {@link JpaOrderService}.
 */
public interface OrderService {

    /** Pedido y evento de outbox en la misma transacción. */
    long place(String customer, String sku, int quantity, BigDecimal unitPrice);

    /** Guarda el pedido y lanza una {@link RuntimeException}: se deshace todo. */
    long placeThenFailUnchecked(String customer);

    /** Guarda el pedido y lanza una excepción checked: con las reglas de Spring, el pedido queda guardado. */
    long placeThenFailChecked(String customer) throws Exception;

    /** Llama a {@link #audit} con {@code this}: el {@code REQUIRES_NEW} se ignora (self-invocation). */
    void placeAndAuditThroughThis(String customer);

    /** Llama a {@link #audit} a través del proxy: la auditoría se confirma aunque lo demás falle. */
    void placeAndAuditThroughProxy(String customer);

    /** Auditoría en su propia transacción ({@code REQUIRES_NEW}). */
    void audit(String message);

    /** Cobra dos veces con la misma clave y atrapa la violación de la restricción dentro de la transacción. */
    String payTwiceSwallowingTheError(long orderId, String idempotencyKey, BigDecimal amount);

    /** Cobro idempotente bien hecho: intenta en su transacción y, si la clave ya existe, relee en otra. */
    long payIdempotently(long orderId, String idempotencyKey, BigDecimal amount) throws Exception;

    long count(Class<?> entity);
}
