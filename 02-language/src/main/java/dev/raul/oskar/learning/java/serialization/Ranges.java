package dev.raul.oskar.learning.java.serialization;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serial;
import java.io.Serializable;

/**
 * La deserialización es un constructor escondido (EJ-86 y EJ-88): crea el objeto <em>sin</em> llamar al constructor de
 * la clase, así que se salta su validación. Un flujo forjado con {@code min > max} produce un {@link NaiveRange}
 * inválido. Dos defensas: validar en {@code readObject} ({@link GuardedRange}), o usar un record ({@link RangeRecord}),
 * que se deserializa <em>pasando por su constructor canónico</em> [16].
 */
public final class Ranges {

    private Ranges() {
    }

    public static final class NaiveRange implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        final int min;
        final int max;

        public NaiveRange(int min, int max) {
            if (min > max) {
                throw new IllegalArgumentException("min > max");
            }
            this.min = min;
            this.max = max;
        }

        public boolean valid() {
            return min <= max;
        }
    }

    public static final class GuardedRange implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        final int min;
        final int max;

        public GuardedRange(int min, int max) {
            if (min > max) {
                throw new IllegalArgumentException("min > max");
            }
            this.min = min;
            this.max = max;
        }

        /** La misma validación que el constructor, al leer. */
        @Serial
        private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            if (min > max) {
                throw new InvalidObjectException("min > max en el flujo: " + min + " > " + max);
            }
        }
    }

    public record RangeRecord(int min, int max) implements Serializable {
        public RangeRecord {
            if (min > max) {
                throw new IllegalArgumentException("min > max");
            }
        }
    }
}
