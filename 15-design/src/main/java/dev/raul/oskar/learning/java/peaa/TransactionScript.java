package dev.raul.oskar.learning.java.peaa;

import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * <b>Transaction Script</b>: un procedimiento por caso de uso que habla directo con la base. Simple y suficiente cuando
 * la lógica es poca; cuando las reglas crecen, se repiten entre scripts y conviene un <b>Domain Model</b>.
 */
public final class TransactionScript {

    private TransactionScript() {
    }

    /** "Aplicar un descuento" de punta a punta: una sentencia, la regla adentro del SQL. */
    public static int applyDiscount(Db db, int percent) throws SQLException {
        try (PreparedStatement ps = db.connection().prepareStatement(
                "UPDATE product SET price_cents = price_cents * (100 - ?) / 100, version = version + 1")) {
            ps.setInt(1, percent);
            db.counted();
            return ps.executeUpdate();
        }
    }
}
