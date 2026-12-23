package dev.raul.oskar.learning.java.immutability;

import java.util.Date;
import java.util.List;

/**
 * Parece inmutable (clase {@code final}, campos {@code final}, sin setters) y no lo es: {@code final} congela la
 * <em>referencia</em>, no el objeto al que apunta. Tres fugas: la lista que llega del llamador, la lista que sale por el
 * getter y un {@link Date}, que es mutable.
 */
public final class FakeImmutable {

    private final String customer;
    private final List<String> skus;
    private final Date placedAt;

    public FakeImmutable(String customer, List<String> skus, Date placedAt) {
        this.customer = customer;
        this.skus = skus;          // fuga 1: guarda la lista del llamador, que puede seguir cambiándola
        this.placedAt = placedAt;  // fuga 2: Date es mutable (setTime)
    }

    public String customer() {
        return customer;
    }

    public List<String> skus() {
        return skus;               // fuga 3: devuelve la lista interna; quien la recibe puede modificarla
    }

    public Date placedAt() {
        return placedAt;
    }
}
