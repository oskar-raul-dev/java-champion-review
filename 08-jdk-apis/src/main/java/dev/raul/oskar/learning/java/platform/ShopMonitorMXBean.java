package dev.raul.oskar.learning.java.platform;

import java.util.Map;

/**
 * Lo que la tienda enseña a quien la opera. El sufijo {@code MXBean} no es decoración: es la convención que hace que JMX traduzca
 * los tipos a unos estándar, y así el cliente no necesita nuestras clases. Con {@code MBean} viajarían serializadas.
 */
public interface ShopMonitorMXBean {

    /** Un record se ve desde fuera como {@code CompositeData} [21]. */
    record Totals(long orders, long rejected) {
    }

    /** Un getter es un atributo de solo lectura. */
    Totals getTotals();

    Map<String, Integer> getCache();

    /** Con getter y setter, un atributo que se puede cambiar en marcha. */
    int getMaxPending();

    void setMaxPending(int maxPending);

    /** Lo demás es una operación. */
    int clearCache();
}
