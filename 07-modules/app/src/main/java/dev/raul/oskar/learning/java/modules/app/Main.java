package dev.raul.oskar.learning.java.modules.app;

/**
 * Recorrido del módulo {@code app}: servicios descubiertos y un intento de tocar internos. Con {@code exec:java} corre en
 * el <em>classpath</em> (el módulo sin nombre): los {@code module-info} se ignoran, el ServiceLoader no ve los
 * {@code provides} (haría falta {@code META-INF/services}) y la reflexión llega a lo interno. Con
 * {@code java -p … -m …} pasa lo contrario; lo comparan las pruebas.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Comisiones sobre 1,000.00: " + Checkout.feesFor(100_000));
        System.out.println("Reflexión sobre lo interno de la API: " + Checkout.peekInternal());
        System.out.println("¿Corre en un módulo con nombre? " + Main.class.getModule().isNamed());
    }
}
