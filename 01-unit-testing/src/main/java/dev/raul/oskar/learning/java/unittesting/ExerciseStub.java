package dev.raul.oskar.learning.java.unittesting;

/**
 * Así empieza cada ejercicio del curso: un stub que lanza {@link UnsupportedOperationException} con el número del
 * ejercicio. Su prueba falla a propósito (rojo) hasta que lo implementas (verde) y luego lo limpias (refactor).
 */
public final class ExerciseStub {

    private ExerciseStub() {
    }

    /** Un ejercicio sin resolver: la firma está, el cuerpo todavía no. */
    public static int shippingCents(int units) {
        throw new UnsupportedOperationException("ejercicio 00");
    }
}
