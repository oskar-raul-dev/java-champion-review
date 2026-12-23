package dev.raul.oskar.learning.java.basics;

import java.util.List;

/**
 * Autoboxing por dentro: javac inserta {@code Integer.valueOf} al envolver e {@code intValue} al desenvolver (se ve
 * con {@code javap -c}). De ahí salen la caché de {@code -128..127}, el {@code ==} entre wrappers y los NPE.
 */
public final class Boxing {

    private Boxing() {
    }

    /** {@code Integer.valueOf} reusa instancias de {@code -128} a {@code 127} (ampliable con {@code -XX:AutoBoxCacheMax}). */
    public static boolean sameInstance(int value) {
        Integer a = value;
        Integer b = value;
        return a == b;
    }

    /** {@code equals} entre wrappers de tipos distintos es {@code false}: {@code Long.valueOf(127).equals(127)}. */
    public static boolean longEqualsInt(long a, int b) {
        Long boxed = a;
        return boxed.equals(b);
    }

    /** Desenvolver {@code null} lanza {@code NullPointerException}, aunque no se vea ninguna llamada a método. */
    public static int unbox(Integer value) {
        return value;
    }

    /**
     * El operador ternario con un {@code Integer} y un {@code int} tiene tipo {@code int}: desenvuelve aunque el
     * resultado se asigne a un {@code Integer}. Con {@code value = null} y {@code useValue = true}, NPE.
     */
    public static Integer ternaryUnboxes(boolean useValue, Integer value) {
        return useValue ? value : 0;
    }

    /** La versión segura: las dos ramas son {@code Integer}, así que no hay desenvoltura. */
    public static Integer ternarySafe(boolean useValue, Integer value) {
        return useValue ? value : Integer.valueOf(0);
    }

    /** Con {@code int} y {@code double}, la promoción numérica convierte el {@code 1} en {@code 1.0}. */
    public static Object ternaryPromotes(boolean flag) {
        return flag ? 1 : 2.0;
    }

    /** {@code List.remove(int)} frente a {@code remove(Object)}: con {@code Integer} gana la sobrecarga sin boxing. */
    public static List<Integer> removeOverload(List<Integer> list, int value) {
        list.remove(value); // quita el elemento en la POSICIÓN value
        return list;
    }

    /** Suma con un acumulador {@code Long}: cada vuelta desenvuelve, suma y vuelve a envolver un objeto nuevo. */
    public static long sumBoxed(int n) {
        Long sum = 0L;
        for (int i = 0; i < n; i++) {
            sum += i;
        }
        return sum;
    }

    /** La misma suma con {@code long}: sin objetos. */
    public static long sumPrimitive(int n) {
        long sum = 0L;
        for (int i = 0; i < n; i++) {
            sum += i;
        }
        return sum;
    }
}
