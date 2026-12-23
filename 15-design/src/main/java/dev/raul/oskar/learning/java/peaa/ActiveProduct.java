package dev.raul.oskar.learning.java.peaa;

import java.sql.SQLException;

/**
 * <b>Active Record</b>: el objeto de dominio sabe guardarse ({@code save}) y buscarse ({@code find}). Es el modelo de
 * Rails y de Panache: cómodo cuando las clases se parecen a las tablas; se complica cuando el dominio no se parece a
 * la base, porque el SQL vive dentro de las reglas.
 */
public final class ActiveProduct {

    private final Db db;
    private Long id;
    private final String sku;
    private long priceCents;
    private long version;

    public ActiveProduct(Db db, String sku, long priceCents) {
        this.db = db;
        this.sku = sku;
        this.priceCents = priceCents;
    }

    public static ActiveProduct find(Db db, long id) throws SQLException {
        var row = new ProductGateway(db).find(id).orElseThrow();
        ActiveProduct p = new ActiveProduct(db, row.sku(), row.priceCents());
        p.id = row.id();
        p.version = row.version();
        return p;
    }

    public void raisePrice(int percent) {
        priceCents = priceCents * (100 + percent) / 100; // la regla de dominio...
    }

    public void save() throws SQLException {
        ProductGateway gateway = new ProductGateway(db); // ...y la persistencia, en la misma clase
        if (id == null) {
            id = gateway.insert(sku, priceCents);
        } else if (!gateway.updatePrice(id, priceCents, version)) {
            throw new IllegalStateException("otro usuario cambió el producto " + sku);
        } else {
            version++;
        }
    }

    public Long id() {
        return id;
    }

    public long priceCents() {
        return priceCents;
    }
}
