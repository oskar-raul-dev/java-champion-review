package dev.raul.oskar.learning.java.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

/**
 * JDBC a mano: lo que {@code @Transactional} esconde. Una transacción es una conexión con autocommit apagado entre un
 * {@code commit} y un {@code rollback}; todo lo que pasa por esa conexión entra o no entra junto.
 */
public final class JdbcTransactions {

    private JdbcTransactions() {
    }

    public static void openAccount(DataSource ds, long id, long balanceCents) throws SQLException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO account (id, balance_cents) VALUES (?, ?)")) {
            ps.setLong(1, id);
            ps.setLong(2, balanceCents);
            ps.executeUpdate();
        }
    }

    public static long balance(DataSource ds, long id) throws SQLException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT balance_cents FROM account WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("no existe la cuenta " + id);
                }
                return rs.getLong(1);
            }
        }
    }

    /**
     * Transfiere entre cuentas en una sola transacción. Si el débito viola el {@code CHECK (balance_cents >= 0)}, el
     * crédito ya hecho se deshace con el rollback: nunca queda dinero creado de la nada.
     */
    public static void transfer(DataSource ds, long from, long to, long cents) throws SQLException {
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement credit = c.prepareStatement(
                         "UPDATE account SET balance_cents = balance_cents + ? WHERE id = ?");
                 PreparedStatement debit = c.prepareStatement(
                         "UPDATE account SET balance_cents = balance_cents - ? WHERE id = ?")) {
                credit.setLong(1, cents);
                credit.setLong(2, to);
                credit.executeUpdate(); // el crédito primero, a propósito: si el débito falla, hay que deshacerlo
                debit.setLong(1, cents);
                debit.setLong(2, from);
                debit.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true); // la conexión vuelve al pool: que no regrese con autocommit apagado
            }
        }
    }

    /**
     * Inserta {@code n} filas con un {@code PreparedStatement} y batch: una sentencia preparada, muchos juegos de
     * parámetros, un viaje a la base por lote en lugar de uno por fila.
     */
    public static int insertBatch(DataSource ds, int n, int batchSize) throws SQLException {
        int inserted = 0;
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO order_line_import (id, sku, quantity) VALUES (?, ?, ?)")) {
            c.setAutoCommit(false);
            for (int i = 0; i < n; i++) {
                ps.setLong(1, i);
                ps.setString(2, "CAF-" + String.format("%04d", i % 10_000));
                ps.setInt(3, 1 + i % 5);
                ps.addBatch();
                if ((i + 1) % batchSize == 0 || i == n - 1) {
                    for (int count : ps.executeBatch()) {
                        inserted += count;
                    }
                }
            }
            c.commit();
            c.setAutoCommit(true);
        }
        return inserted;
    }
}
