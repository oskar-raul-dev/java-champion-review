package dev.raul.oskar.learning.java.annotationprocessing.processor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Pide un builder para un record. {@link BuilderProcessor} lo genera al compilar.
 *
 * <p>Con retención {@code SOURCE} basta: el procesador la lee del fuente y en el {@code .class} ya no hace falta.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)
public @interface GenerateBuilder {
}
