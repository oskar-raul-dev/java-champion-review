package dev.raul.oskar.learning.java.classloading;

/** Recorrido de la lección {@code classloading}: la jerarquía de classloaders y cuándo se inicializa una clase. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Cadena de la app: " + Loaders.chain(Main.class.getClassLoader()));
        System.out.println("String lo carga: " + String.class.getClassLoader() + " (bootstrap)");
        System.out.println("java.sql.Driver lo carga: " + java.sql.Driver.class.getClassLoader().getName());
        Class.forName(InitOrder.Catalog.class.getName(), false, Main.class.getClassLoader());
        System.out.println("Tras cargar sin inicializar: " + InitOrder.LOG);
        System.out.println("Catalog.size() = " + InitOrder.Catalog.size() + " → " + InitOrder.LOG);
    }
}
