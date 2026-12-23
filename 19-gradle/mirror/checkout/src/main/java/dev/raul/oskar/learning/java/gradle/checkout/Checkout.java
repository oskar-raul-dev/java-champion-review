package dev.raul.oskar.learning.java.gradle.checkout;

import dev.raul.oskar.learning.java.gradle.money.Money;

/** La aplicación: usa {@code money} y nada más. {@code ./gradlew :checkout:run}. */
public final class Checkout {

    private Checkout() {
    }

    public static Money total(long cents) {
        return new Money(cents).withTax(16);
    }

    public static void main(String[] args) {
        String slf4j = org.slf4j.Logger.class.getPackage().getImplementationVersion();
        System.out.println("Total: " + total(32_500).cents() + " centavos; SLF4J en el classpath: " + slf4j);
    }
}
