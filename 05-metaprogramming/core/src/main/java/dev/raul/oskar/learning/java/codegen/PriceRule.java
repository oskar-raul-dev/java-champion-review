package dev.raul.oskar.learning.java.codegen;

/** Una regla de precio de la Tienda: lo que implementan las clases generadas en runtime. */
public interface PriceRule {

    long apply(long cents);
}
