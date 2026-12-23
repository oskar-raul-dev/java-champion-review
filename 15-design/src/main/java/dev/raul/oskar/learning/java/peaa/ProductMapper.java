package dev.raul.oskar.learning.java.peaa;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * <b>Data Mapper</b> con <b>Identity Map</b>: traduce entre filas y objetos de dominio, y recuerda los objetos que ya
 * cargó. Dentro de una sesión, el mismo id es la misma instancia y el segundo {@code find} no va a la base: es el
 * contexto de persistencia de Hibernate (lección {@code persistence}).
 */
public final class ProductMapper {

    private final ProductGateway gateway;
    private final Map<Long, Product> identityMap = new HashMap<>();

    public ProductMapper(Db db) {
        this.gateway = new ProductGateway(db);
    }

    public Optional<Product> find(long id) throws SQLException {
        Product cached = identityMap.get(id);
        if (cached != null) {
            return Optional.of(cached);
        }
        Optional<Product> loaded = gateway.find(id)
                .map(r -> new Product(r.id(), r.sku(), Money.mxn(r.priceCents()), r.version()));
        loaded.ifPresent(p -> identityMap.put(p.id(), p));
        return loaded;
    }

    public long insert(Product product) throws SQLException {
        return gateway.insert(product.sku(), product.price().cents());
    }

    /** Guarda los cambios con bloqueo optimista; {@code false} si otro usuario cambió el producto antes. */
    public boolean update(Product product) throws SQLException {
        return gateway.updatePrice(product.id(), product.price().cents(), product.version());
    }
}
