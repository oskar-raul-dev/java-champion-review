package dev.raul.oskar.learning.java.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

/**
 * Las anomalías de cada nivel de aislamiento, reproducidas con dos conexiones intercaladas a mano (sin hilos: el orden
 * de las operaciones es exacto). Medido en H2 2.6:
 *
 * <ul>
 *   <li>READ UNCOMMITTED: <em>dirty read</em>, se ve lo que otra transacción no ha confirmado.</li>
 *   <li>READ COMMITTED (el valor por defecto en H2, PostgreSQL y Oracle): <em>non-repeatable read</em> y
 *       <em>lost update</em>.</li>
 *   <li>REPEATABLE READ (el de MySQL/InnoDB): la segunda lectura repite la primera; el lost update se rechaza con
 *       SQLSTATE 40001 y hay que reintentar.</li>
 * </ul>
 */
public final class IsolationAnomalies {

    /** Lo que vio la transacción lectora: antes, durante (sin commit del otro) y después del commit del otro. */
    public record Reads(long before, long whileUncommitted, long afterCommit) {

        public boolean dirtyRead() {
            return whileUncommitted != before;
        }

        public boolean nonRepeatableRead() {
            return afterCommit != before;
        }
    }

    /** Resultado del lost update: el saldo final, o el SQLSTATE si la base rechazó la segunda escritura. */
    public record LostUpdate(long finalBalance, String rejectedWithSqlState) {

        public boolean rejected() {
            return rejectedWithSqlState != null;
        }
    }

    private IsolationAnomalies() {
    }

    /** Una transacción lee tres veces la cuenta mientras otra le suma 1 centavo y confirma. */
    public static Reads reads(DataSource ds, long account, int isolation) throws SQLException {
        try (Connection reader = ds.getConnection(); Connection writer = ds.getConnection()) {
            reader.setAutoCommit(false);
            reader.setTransactionIsolation(isolation);
            writer.setAutoCommit(false);
            try {
                long before = balance(reader, account);
                add(writer, account, 1);
                long during = balance(reader, account);
                writer.commit();
                long after = balance(reader, account);
                reader.commit();
                return new Reads(before, during, after);
            } finally {
                reader.setAutoCommit(true);
                writer.setAutoCommit(true);
            }
        }
    }

    /**
     * Dos transacciones leen el saldo, cada una calcula {@code saldo + 10} en Java y lo escribe. Con READ COMMITTED
     * la segunda pisa a la primera: se depositaron 20 y el saldo subió 10.
     */
    public static LostUpdate lostUpdate(DataSource ds, long account, int isolation) throws SQLException {
        try (Connection first = ds.getConnection(); Connection second = ds.getConnection()) {
            for (Connection c : new Connection[] {first, second}) {
                c.setAutoCommit(false);
                c.setTransactionIsolation(isolation);
            }
            try {
                long seenByFirst = balance(first, account);
                long seenBySecond = balance(second, account);
                set(second, account, seenBySecond + 10);
                second.commit();
                try {
                    set(first, account, seenByFirst + 10); // read-modify-write con un valor viejo
                    first.commit();
                } catch (SQLException e) {
                    first.rollback();
                    return new LostUpdate(JdbcTransactions.balance(ds, account), e.getSQLState());
                }
                return new LostUpdate(JdbcTransactions.balance(ds, account), null);
            } finally {
                first.setAutoCommit(true);
                second.setAutoCommit(true);
            }
        }
    }

    private static long balance(Connection c, long account) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT balance_cents FROM account WHERE id = ?")) {
            ps.setLong(1, account);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private static void add(Connection c, long account, long cents) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE account SET balance_cents = balance_cents + ? WHERE id = ?")) {
            ps.setLong(1, cents);
            ps.setLong(2, account);
            ps.executeUpdate();
        }
    }

    private static void set(Connection c, long account, long cents) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE account SET balance_cents = ? WHERE id = ?")) {
            ps.setLong(1, cents);
            ps.setLong(2, account);
            ps.executeUpdate();
        }
    }
}
