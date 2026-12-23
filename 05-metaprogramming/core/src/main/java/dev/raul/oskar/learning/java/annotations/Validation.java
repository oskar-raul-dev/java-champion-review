package dev.raul.oskar.learning.java.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Un Jakarta Validation de bolsillo: las restricciones son anotaciones sobre los componentes de un record, y un
 * validador las lee por reflexión. Así trabajan Bean Validation, JPA y Jackson: la anotación solo declara, el
 * framework hace.
 */
public final class Validation {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.RECORD_COMPONENT)
    public @interface NotBlank {
        String message() default "no puede estar vacío";
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.RECORD_COMPONENT)
    public @interface Range {
        long min() default Long.MIN_VALUE;

        long max() default Long.MAX_VALUE;
    }

    private Validation() {
    }

    /** Los mensajes de las restricciones que no se cumplen, en el orden de los componentes. */
    public static List<String> validate(Record value) throws ReflectiveOperationException {
        List<String> violations = new ArrayList<>();
        for (RecordComponent c : value.getClass().getRecordComponents()) {
            Object v = c.getAccessor().invoke(value);
            NotBlank notBlank = c.getAnnotation(NotBlank.class);
            if (notBlank != null && (v == null || v.toString().isBlank())) {
                violations.add(c.getName() + ": " + notBlank.message());
            }
            Range range = c.getAnnotation(Range.class);
            if (range != null && v instanceof Number n && (n.longValue() < range.min() || n.longValue() > range.max())) {
                violations.add(c.getName() + ": fuera de [" + range.min() + ", " + range.max() + "]");
            }
        }
        return violations;
    }
}
