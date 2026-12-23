package dev.raul.oskar.learning.java.annotationprocessing.processor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declara que la clase es un proveedor de un servicio de {@link java.util.ServiceLoader}. {@link ServiceProcessor}
 * escribe el archivo de {@code META-INF/services}, como hace AutoService de Google.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)
public @interface Provides {

    /** El servicio (interfaz o clase) que implementa. */
    Class<?> value();
}
