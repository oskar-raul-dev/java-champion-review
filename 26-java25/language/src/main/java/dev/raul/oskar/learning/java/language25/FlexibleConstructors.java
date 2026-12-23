package dev.raul.oskar.learning.java.language25;

/**
 * Flexible constructor bodies [25] (JEP 513): sentencias antes de {@code super(…)} o {@code this(…)}. Antes, validar
 * un argumento antes de llamar al constructor del padre obligaba a un método estático auxiliar metido en la llamada.
 * Ahora se valida y se calcula primero, e incluso se asignan campos propios (para que el constructor del padre, si
 * llama a un método sobrescrito, vea el campo ya inicializado). Sigue prohibido usar {@code this} (leer campos, llamar
 * métodos) antes de {@code super}: es el "contexto de construcción temprana".
 */
public final class FlexibleConstructors {

    private FlexibleConstructors() {
    }

    /** El padre llama a un método sobrescribible en su constructor (mala práctica, pero común en código legado). */
    public static class Product {
        private final String label;

        @SuppressWarnings("this-escape") // a propósito: es el problema que los constructores flexibles alivian
        public Product(String sku) {
            this.label = describe(sku);
        }

        protected String describe(String sku) {
            return sku;
        }

        public String label() {
            return label;
        }
    }

    /** Antes de 25, {@code currency} seguía en {@code null} cuando el padre llamaba a {@code describe}. */
    public static final class PricedProduct extends Product {
        private final String currency;

        public PricedProduct(String sku, String currency) {
            if (sku == null || !sku.matches("[A-Z]{3}-\\d{4}")) {   // validar antes de super
                throw new IllegalArgumentException("SKU inválido: " + sku);
            }
            this.currency = currency;                               // asignar un campo propio antes de super
            super(sku);
        }

        @Override
        protected String describe(String sku) {
            return sku + " (" + currency + ")"; // con JEP 513 ya ve la moneda
        }
    }
}
