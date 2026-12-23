package dev.raul.oskar.learning.java.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcConnectionPool;

/**
 * Bases H2 en memoria para la lección: cada prueba crea la suya con un nombre único, así no comparten datos. El pool
 * es el de H2 ({@link JdbcConnectionPool}): lo mínimo que hace un pool (reusar conexiones y limitar cuántas hay).
 * En producción se usa HikariCP, que además valida conexiones, mide tiempos y expulsa las viejas.
 */
public final class Database {

    private Database() {
    }

    /** Una base en memoria que vive mientras el pool esté abierto ({@code DB_CLOSE_DELAY=-1}). */
    public static JdbcConnectionPool inMemory(String name) {
        JdbcConnectionPool pool = JdbcConnectionPool.create("jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1", "sa", "");
        pool.setMaxConnections(20);
        return pool;
    }

    /** Ejecuta sentencias DDL o DML sueltas, cada una en su propia transacción (autocommit). */
    public static void execute(DataSource ds, String... statements) {
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            for (String sql : statements) {
                s.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /** El esquema de las demos de JDBC: cuentas para transferir y stock con versión para el locking. */
    public static void createJdbcSchema(DataSource ds) {
        execute(ds,
                "CREATE TABLE account (id BIGINT PRIMARY KEY, balance_cents BIGINT NOT NULL CHECK (balance_cents >= 0))",
                "CREATE TABLE stock (sku VARCHAR(8) PRIMARY KEY, available INT NOT NULL, version BIGINT NOT NULL)",
                "CREATE TABLE order_line_import (id BIGINT PRIMARY KEY, sku VARCHAR(8) NOT NULL, quantity INT NOT NULL)");
    }
}
