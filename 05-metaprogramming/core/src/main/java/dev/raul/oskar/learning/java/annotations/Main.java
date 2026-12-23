package dev.raul.oskar.learning.java.annotations;

import dev.raul.oskar.learning.java.annotations.Validation.NotBlank;
import dev.raul.oskar.learning.java.annotations.Validation.Range;

/** Recorrido de la lección {@code annotations}: un validador que lee restricciones declaradas con anotaciones. */
public final class Main {

    record Line(@NotBlank String sku, @Range(min = 1, max = 99) int quantity) {
    }

    private Main() {
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        System.out.println("Line(\"CAF-0001\", 2): " + Validation.validate(new Line("CAF-0001", 2)));
        System.out.println("Line(\" \", 0):        " + Validation.validate(new Line(" ", 0)));
    }
}
