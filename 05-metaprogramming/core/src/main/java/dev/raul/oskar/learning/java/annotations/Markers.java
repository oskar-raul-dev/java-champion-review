package dev.raul.oskar.learning.java.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Las anotaciones de la lección, cada una para mostrar una meta-anotación: la retención (SOURCE, CLASS, RUNTIME), el
 * destino, la herencia, la repetición [8] y las anotaciones de tipo [8].
 */
public final class Markers {

    private Markers() {
    }

    /** Solo existe en el código fuente: la usan el compilador y los procesadores ({@code @Override} es así). */
    @Retention(RetentionPolicy.SOURCE)
    @Target(ElementType.TYPE)
    public @interface SourceOnly {
    }

    /** Llega al .class pero la reflexión no la ve (la retención por defecto): para herramientas de bytecode. */
    @Retention(RetentionPolicy.CLASS)
    @Target(ElementType.TYPE)
    public @interface ClassOnly {
    }

    /** Visible en runtime, con elementos y valores por defecto. */
    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.RECORD_COMPONENT})
    public @interface Column {
        String name();

        int length() default 255;

        boolean nullable() default true;
    }

    /** Se hereda a las subclases, pero solo en clases (no en interfaces ni métodos). */
    @Inherited
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Audited {
        String value() default "ventas";
    }

    /** Repetible [8]: varias en el mismo elemento; el compilador las guarda en el contenedor {@link Roles}. */
    @Repeatable(Roles.class)
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    public @interface Role {
        String value();
    }

    /** El contenedor de {@link Role}. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    public @interface Roles {
        Role[] value();
    }

    /** Anotación de tipo [8]: va en cualquier uso de un tipo ({@code List<@NonEmpty String>}). */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE_USE)
    public @interface NonEmpty {
    }

    /** Una meta-anotación: marca anotaciones que convierten a una clase en "componente" (como Spring). */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    public @interface Component {
    }

    /** Una anotación compuesta: lleva {@link Component} encima, así que una clase con {@code @Service} es componente. */
    @Component
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface Service {
    }
}
