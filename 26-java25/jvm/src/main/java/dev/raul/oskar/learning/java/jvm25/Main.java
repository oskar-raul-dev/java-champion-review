package dev.raul.oskar.learning.java.jvm25;

/** Recorrido de la lección {@code jvm25}: el tamaño de los objetos en esta JVM (prueba con -XX:+UseCompactObjectHeaders). */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ObjectSizes.main(args);
        System.out.println("Con compact headers: java -XX:+UseCompactObjectHeaders -cp 26-java25/jvm/target/classes "
                + ObjectSizes.class.getName());
    }
}
