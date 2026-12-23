package dev.raul.oskar.learning.java.junit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.TestAbortedException;

/**
 * Un {@link TestExecutionExceptionHandler}: una prueba marcada con {@link KnownBug} que falla con el tipo de excepción
 * declarado se reporta como abortada (omitida con motivo), no como fallo. Una anotación propia con
 * {@code @ExtendWith} adentro: el registro declarativo "compuesto" que usan las librerías.
 */
public final class KnownBugExtension implements TestExecutionExceptionHandler {

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ExtendWith(KnownBugExtension.class)
    public @interface KnownBug {
        String ticket();

        Class<? extends Throwable> failsWith();
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        KnownBug bug = context.getRequiredTestMethod().getAnnotation(KnownBug.class);
        if (bug != null && bug.failsWith().isInstance(throwable)) {
            throw new TestAbortedException("error conocido " + bug.ticket() + ": " + throwable.getMessage());
        }
        throw throwable;
    }
}
