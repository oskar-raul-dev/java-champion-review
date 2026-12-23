package dev.raul.oskar.learning.java.dataaccess;

import java.util.List;
import java.util.Optional;

/**
 * El contrato del catálogo, implementado con cuatro librerías para comparar cómo escribe cada una el mismo SQL:
 * JDBC puro, JDBI, MyBatis y jOOQ.
 */
public interface Catalog {

    /** Un producto. */
    record Product(long id, String sku, String name, long priceCents) {
    }

    /** Pedidos y total por cliente: una agregación con GROUP BY. */
    record CustomerTotals(String customer, int orders, long totalCents) {
    }

    Optional<Product> bySku(String sku);

    List<Product> cheaperThan(long cents);

    List<CustomerTotals> totalsByCustomer();

    /** SQL dinámico: cada filtro es opcional ({@code null} = sin filtro). */
    List<Product> search(String nameContains, Long maxPriceCents);
}
