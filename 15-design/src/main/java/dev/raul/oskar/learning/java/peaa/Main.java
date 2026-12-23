package dev.raul.oskar.learning.java.peaa;

/** Recorrido de la lección {@code peaa}: Identity Map y Lazy Load contados en consultas. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        try (Db db = new Db("peaa-main")) {
            long id = new ProductGateway(db).insert("CAF-0001", 12_000);
            ProductMapper mapper = new ProductMapper(db);
            db.resetQueries();
            Product a = mapper.find(id).orElseThrow();
            Product b = mapper.find(id).orElseThrow();
            System.out.println("Identity Map: misma instancia = " + (a == b) + ", consultas = " + db.queries());
            System.out.println("Special Case: " + new Customers(java.util.Map.of()).find("nadie@example.com").greeting());
        }
    }
}
