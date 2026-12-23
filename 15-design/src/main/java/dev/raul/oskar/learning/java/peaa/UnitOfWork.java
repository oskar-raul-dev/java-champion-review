package dev.raul.oskar.learning.java.peaa;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * <b>Unit of Work</b>: anota lo nuevo y lo modificado durante un caso de uso y lo escribe todo junto al final, en una
 * transacción. Las escrituras se agrupan y salen en orden, y si algo falla no queda nada a medias. Es el
 * {@code flush} de Hibernate (que además detecta los cambios solo: <em>dirty checking</em>).
 */
public final class UnitOfWork {

    private final Db db;
    private final ProductMapper mapper;
    private final List<Product> created = new ArrayList<>();
    private final Set<Product> dirty = new LinkedHashSet<>();

    public UnitOfWork(Db db, ProductMapper mapper) {
        this.db = db;
        this.mapper = mapper;
    }

    public void registerNew(Product p) {
        created.add(p);
    }

    public void registerDirty(Product p) {
        dirty.add(p);
    }

    /** Escribe todo en una transacción; si un update pierde el bloqueo optimista, deshace todo. */
    public void commit() throws SQLException {
        Connection c = db.connection();
        c.setAutoCommit(false);
        try {
            for (Product p : created) {
                mapper.insert(p);
            }
            for (Product p : dirty) {
                if (!mapper.update(p)) {
                    throw new SQLException("conflicto de versión en " + p.sku());
                }
            }
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
            created.clear();
            dirty.clear();
        }
    }
}
