package dev.raul.oskar.learning.java.architecture.domain;

import java.util.Optional;

/**
 * <b>Repository</b> (DDD) y puerto de salida (hexagonal): una "colección" de pedidos. El dominio no sabe si detrás hay
 * memoria, JDBC o un servicio remoto; los adaptadores lo deciden.
 */
public interface OrderRepository {
    OrderId nextId();

    void save(Order order);

    Optional<Order> byId(OrderId id);
}
