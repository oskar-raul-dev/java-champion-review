package dev.raul.oskar.learning.java.serialization;

import java.io.Serial;
import java.io.Serializable;

/**
 * Un pedido serializable. {@code serialVersionUID} explícito: sin él, la JVM calcula uno a partir de la estructura de
 * la clase, y cualquier cambio (un método nuevo) lo cambia y rompe la lectura de los datos viejos. {@code transient}
 * excluye un campo: al deserializar vuelve con su valor por defecto, no con el de su inicializador.
 */
public final class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final long totalCents;
    private transient String displayCache = "calculado"; // no se guarda; al leer queda en null

    public Order(String id, long totalCents) {
        this.id = id;
        this.totalCents = totalCents;
    }

    public String id() {
        return id;
    }

    public long totalCents() {
        return totalCents;
    }

    public String displayCache() {
        return displayCache;
    }
}
