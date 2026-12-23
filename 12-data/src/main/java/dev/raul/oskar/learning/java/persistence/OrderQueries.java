package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;

/**
 * El problema N+1 y sus dos arreglos. Las tres consultas devuelven lo mismo (el total de cada pedido); cambian las
 * sentencias SQL: 1 + N, 1 y 1.
 */
public final class OrderQueries {

    private OrderQueries() {
    }

    /** Una consulta por los pedidos y, al tocar {@code lines} de cada uno, otra por sus líneas: 1 + N. */
    public static List<BigDecimal> totalsLazy(EntityManager em) {
        return em.createQuery("select o from ShopOrder o order by o.id", ShopOrder.class)
                .getResultList().stream()
                .map(ShopOrder::total)
                .toList();
    }

    /** {@code join fetch}: los pedidos y sus líneas en un solo SELECT con JOIN. */
    public static List<BigDecimal> totalsJoinFetch(EntityManager em) {
        return em.createQuery("select o from ShopOrder o join fetch o.lines order by o.id", ShopOrder.class)
                .getResultList().stream()
                .map(ShopOrder::total)
                .toList();
    }

    /** Un entity graph: la misma consulta de siempre, con una pista que dice qué cargar además. */
    public static List<BigDecimal> totalsEntityGraph(EntityManager em) {
        EntityGraph<ShopOrder> graph = em.createEntityGraph(ShopOrder.class);
        graph.addAttributeNodes("lines");
        return em.createQuery("select o from ShopOrder o order by o.id", ShopOrder.class)
                .setHint("jakarta.persistence.fetchgraph", graph)
                .getResultList().stream()
                .map(ShopOrder::total)
                .toList();
    }
}
