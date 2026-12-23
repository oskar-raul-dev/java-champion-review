package dev.raul.oskar.learning.java.persistence;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Un {@code @Transactional} de juguete. Solo tiene efecto cuando el método se llama a través del proxy de
 * {@link TxProxy}, igual que el de Spring: una llamada {@code this.metodo()} desde la misma clase no pasa por el proxy.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Tx {

    /** {@code true} = {@code REQUIRES_NEW}: suspende la transacción actual y abre otra. {@code false} = {@code REQUIRED}. */
    boolean requiresNew() default false;
}
