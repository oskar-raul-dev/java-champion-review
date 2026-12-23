package dev.raul.oskar.learning.java.dataaccess;

import java.util.List;

/** Recorrido de la lección {@code dataaccess}: la misma búsqueda con cuatro librerías y el SQL que manda cada una. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try (var pool = Databases.pool("main", 4)) {
            System.out.println("Migraciones aplicadas: " + Databases.migrate(pool));
            List<String> log = Databases.newLog();
            var db = Databases.recording(pool, log);
            for (Catalog catalog : List.of(new JdbcCatalog(db), new JdbiCatalog(db), new MyBatisCatalog(db), new JooqCatalog(db))) {
                log.clear();
                var found = catalog.search("café", 15_000L);
                System.out.printf("%-15s %s%n                %s%n", catalog.getClass().getSimpleName(), found.stream().map(Catalog.Product::sku).toList(), log);
            }
        }
    }
}
