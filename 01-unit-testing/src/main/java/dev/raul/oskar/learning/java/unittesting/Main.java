package dev.raul.oskar.learning.java.unittesting;

/**
 * Recorrido de la lección {@code unittesting}: un carrito para mirar. La verdad está en {@code UnittestingTest}; este
 * {@code main} solo imprime, y nadie revisa que lo impreso sea correcto.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Cart cart = new Cart();
        cart.add("CAF-0001", 12, Money.mxn(12_000));
        cart.add("TAZ-0001", 2, Money.mxn(8_500));
        cart.lines().forEach(l -> System.out.printf("%-9s × %3d  %s%n", l.sku(), l.quantity(), l.subtotal().format()));
        System.out.println("Total con descuento por volumen: " + cart.total().format());
        System.out.println("Ahora corre: ./mvnw -f 01-unit-testing/pom.xml test -Dtest='UnittestingTest'");
    }
}
