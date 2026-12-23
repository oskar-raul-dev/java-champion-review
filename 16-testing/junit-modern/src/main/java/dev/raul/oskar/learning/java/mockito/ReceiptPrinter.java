package dev.raul.oskar.learning.java.mockito;

/**
 * Un colaborador que {@link Checkout} crea con {@code new} adentro: no se puede inyectar, así que para aislarlo hace
 * falta {@code MockedConstruction} (Mockito 3.5+). Que haga falta es una señal de diseño: mejor inyectarlo.
 */
public final class ReceiptPrinter {

    public void print(String chargeId, long cents) {
        System.out.printf("Recibo %s: %d centavos%n", chargeId, cents);
    }
}
