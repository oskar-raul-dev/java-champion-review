package dev.raul.oskar.learning.java.peaa;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Una base H2 en memoria con el esquema de la lección, y un contador de consultas: los patrones de PEAA se comparan
 * por cuántas veces van a la base.
 */
public final class Db implements AutoCloseable {

    private final Connection connection;
    private final AtomicInteger queries = new AtomicInteger();

    public Db(String name) throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1");
        try (Statement s = connection.createStatement()) {
            s.execute("CREATE TABLE product (id BIGINT AUTO_INCREMENT PRIMARY KEY, sku VARCHAR(8) UNIQUE NOT NULL, "
                    + "price_cents BIGINT NOT NULL, version BIGINT NOT NULL DEFAULT 0)");
            s.execute("CREATE TABLE order_line (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT NOT NULL, "
                    + "sku VARCHAR(8) NOT NULL, quantity INT NOT NULL)");
        }
    }

    public Connection connection() {
        return connection;
    }

    /** Cada patrón llama a esto al ejecutar una consulta, para poder contarlas. */
    public void counted() {
        queries.incrementAndGet();
    }

    public int queries() {
        return queries.get();
    }

    public void resetQueries() {
        queries.set(0);
    }

    @Override
    public void close() throws SQLException {
        try (Statement s = connection.createStatement()) {
            s.execute("DROP ALL OBJECTS");
        }
        connection.close();
    }
}
