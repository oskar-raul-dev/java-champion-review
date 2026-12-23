package dev.raul.oskar.learning.java.generics;

import java.util.Collection;
import java.util.Iterator;

/**
 * Cotas. {@code <T extends Comparable<? super T>>} (la firma de {@code Collections.max}) acepta tipos que se comparan
 * con un supertipo suyo: {@code LocalDate} implementa {@code Comparable<ChronoLocalDate>}, no
 * {@code Comparable<LocalDate>}, y con la cota ingenua {@code <T extends Comparable<T>>} no compilaría. La cota
 * recursiva {@code B extends Builder<B>} es la misma idea que {@code Enum<E extends Enum<E>>}: un tipo que se nombra a
 * sí mismo para que los métodos heredados devuelvan el tipo concreto.
 */
public final class Bounds {

    private Bounds() {
    }

    public static <T extends Comparable<? super T>> T max(Collection<? extends T> items) {
        Iterator<? extends T> it = items.iterator();
        if (!it.hasNext()) {
            throw new IllegalArgumentException("colección vacía");
        }
        T best = it.next();
        while (it.hasNext()) {
            T next = it.next();
            if (next.compareTo(best) > 0) {
                best = next;
            }
        }
        return best;
    }

    /** Builder con cota recursiva: los métodos de la base devuelven el builder concreto, sin casts. */
    public abstract static class NotificationBuilder<B extends NotificationBuilder<B>> {
        protected String to;
        protected String text;

        public B to(String to) {
            this.to = to;
            return self();
        }

        public B text(String text) {
            this.text = text;
            return self();
        }

        protected abstract B self();
    }

    public static final class EmailBuilder extends NotificationBuilder<EmailBuilder> {
        private String subject = "";

        public EmailBuilder subject(String subject) {
            this.subject = subject;
            return this;
        }

        @Override
        protected EmailBuilder self() {
            return this;
        }

        public String build() {
            return "Para: " + to + " | " + subject + " | " + text;
        }
    }
}
