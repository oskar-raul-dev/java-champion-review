package dev.raul.oskar.learning.java.ant;

/** Un recibo mínimo que el build de Ant compila, empaqueta y corre. */
public final class Receipt {

    private Receipt() {
    }

    public static void main(String[] args) {
        String version = Receipt.class.getPackage().getImplementationVersion();
        System.out.println("Recibo de la tienda, versión " + version + ": total 24000 centavos");
    }
}
