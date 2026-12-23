package dev.raul.oskar.learning.java.junit;

import java.util.HashMap;
import java.util.Map;

/** Un inventario en memoria: lo que las extensiones de la lección preparan e inyectan en las pruebas. */
public final class Inventory {

    private final Map<String, Integer> units = new HashMap<>();

    public Inventory put(String sku, int quantity) {
        units.put(sku, quantity);
        return this;
    }

    public boolean reserve(String sku, int quantity) {
        int available = units.getOrDefault(sku, 0);
        if (available < quantity) {
            return false;
        }
        units.put(sku, available - quantity);
        return true;
    }

    public int available(String sku) {
        return units.getOrDefault(sku, 0);
    }
}
