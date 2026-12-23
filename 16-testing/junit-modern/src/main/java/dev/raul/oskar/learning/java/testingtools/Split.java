package dev.raul.oskar.learning.java.testingtools;

/**
 * Repartir un monto en partes "lo más iguales posible" (el método del mayor residuo): el ejemplo clásico de property
 * based testing. Con ejemplos es fácil olvidar un caso; con propiedades ("la suma es el total", "ninguna parte
 * difiere en más de un centavo") jqwik busca el contraejemplo solo.
 */
public final class Split {

    private Split() {
    }

    public static long[] evenly(long cents, int parts) {
        if (cents < 0 || parts <= 0) {
            throw new IllegalArgumentException("monto o partes inválidos: " + cents + " / " + parts);
        }
        long[] result = new long[parts];
        long base = cents / parts;
        long remainder = cents % parts;
        for (int i = 0; i < parts; i++) {
            result[i] = base + (i < remainder ? 1 : 0); // los primeros reciben el centavo sobrante
        }
        return result;
    }

    /**
     * La versión ingenua que se ve en código real: redondea cada parte y pierde (o inventa) centavos. Las propiedades la
     * atrapan con un contraejemplo mínimo.
     */
    public static long[] naive(long cents, int parts) {
        long[] result = new long[parts];
        for (int i = 0; i < parts; i++) {
            result[i] = Math.round((double) cents / parts);
        }
        return result;
    }
}
