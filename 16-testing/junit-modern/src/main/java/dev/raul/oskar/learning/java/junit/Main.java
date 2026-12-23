package dev.raul.oskar.learning.java.junit;

/** Recorrido del módulo {@code junit-modern}: lo interesante está en las pruebas y sus extensiones. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Inventory inventory = new Inventory().put("CAF-0001", 3);
        System.out.println("Reserva de 2: " + inventory.reserve("CAF-0001", 2) + "; quedan " + inventory.available("CAF-0001"));
        System.out.println("Money.parse(\"12.50 MXN\") = " + Money.parse("12.50 MXN"));
        System.out.println("Corre: ./mvnw -f 16-testing/pom.xml -pl junit-modern test -Dtest='JunitTest'");
    }
}
