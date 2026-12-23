package dev.raul.oskar.learning.java.gradle;

/** La aplicación del proyecto Groovy: {@code ./gradlew run} le pasa {@code 32500} como argumento. */
public final class Main {

    private Main() {
    }

    public static long withTax(long cents, int percent) {
        return cents + cents * percent / 100;
    }

    public static void main(String[] args) {
        long cents = args.length > 0 ? Long.parseLong(args[0]) : 10_000;
        System.out.println("Con IVA: " + withTax(cents, 16) + " centavos");
    }
}
