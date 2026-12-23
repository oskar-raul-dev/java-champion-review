package dev.raul.oskar.learning.java.dataaccess;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;

/**
 * La infraestructura común: un pool HikariCP sobre H2 en memoria, las migraciones de Flyway
 * ({@code db/migration/V1__catalog.sql}, {@code V2__orders.sql}) y un {@code DataSource} que anota cada SQL que se
 * prepara, para ver lo que escribe o genera cada librería.
 */
public final class Databases {

    private Databases() {
    }

    /** Un pool sobre una base H2 nueva. */
    public static HikariDataSource pool(String name, int size) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1");
        config.setMaximumPoolSize(size);
        config.setConnectionTimeout(250); // el mínimo que acepta Hikari
        config.setPoolName("tienda-" + name);
        return new HikariDataSource(config);
    }

    /** Aplica las migraciones pendientes; devuelve cuántas aplicó. */
    public static int migrate(DataSource dataSource) {
        return Flyway.configure().dataSource(dataSource).load().migrate().migrationsExecuted;
    }

    /** Un {@code DataSource} que anota el SQL de cada {@code prepareStatement} en {@code log}. */
    public static DataSource recording(DataSource target, List<String> log) {
        return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(), new Class<?>[] {DataSource.class},
                (proxy, method, args) -> {
                    Object result = method.invoke(target, args);
                    if (result instanceof Connection connection && method.getName().equals("getConnection")) {
                        return recordingConnection(connection, log);
                    }
                    return result;
                });
    }

    private static Connection recordingConnection(Connection target, List<String> log) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("prepareStatement")) {
                        log.add(((String) args[0]).replaceAll("\\s+", " ").strip());
                    }
                    try {
                        return method.invoke(target, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    public static List<String> newLog() {
        return new CopyOnWriteArrayList<>();
    }
}
