package dev.raul.oskar.learning.java.persistence;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import org.hibernate.resource.jdbc.spi.StatementInspector;

/**
 * Anota cada sentencia SQL que Hibernate prepara. Es la forma de probar el N+1 y el momento del flush: contar
 * sentencias, no adivinar. En un proyecto real se usa lo mismo con un proxy de JDBC (datasource-proxy, p6spy).
 */
public final class SqlCounter implements StatementInspector {

    private static final long serialVersionUID = 1L;

    private final CopyOnWriteArrayList<String> statements = new CopyOnWriteArrayList<>(); // serializable, como pide StatementInspector

    @Override
    public String inspect(String sql) {
        statements.add(sql);
        return sql;
    }

    public void reset() {
        statements.clear();
    }

    public List<String> statements() {
        return List.copyOf(statements);
    }

    public long count(String verb) {
        String prefix = verb.toLowerCase(Locale.ROOT);
        return statements.stream().filter(s -> s.trim().toLowerCase(Locale.ROOT).startsWith(prefix)).count();
    }
}
