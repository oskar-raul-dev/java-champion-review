package dev.raul.oskar.learning.java.mockito;

import static org.mockito.Mockito.mock;

/** Un programa mínimo que mockea una clase {@code final}: corrido en otra JVM, muestra el aviso de JEP 451. */
public final class SelfAttach {

    private SelfAttach() {
    }

    public static void main(String[] args) {
        ReceiptPrinter printer = mock(ReceiptPrinter.class);
        printer.print("CH-1", 1);
        System.out.println("mock listo: " + printer.getClass().getName());
    }
}
