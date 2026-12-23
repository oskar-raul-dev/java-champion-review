package dev.raul.oskar.learning.java.language25;

import java.time.LocalDate;
import java.util.List;

/** Recorrido de la lección {@code language25} (JDK 25, con preview). */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("parseOrZero(\"x\") = " + Unnamed.parseOrZero("x"));
        System.out.println("Producto con moneda vista por el padre: " + new FlexibleConstructors.PricedProduct("CAF-0001", "MXN").label());
        System.out.println("1,500 g: " + PrimitivePatterns.sizeClass(1_500) + "; ¿300 cabe en byte? " + PrimitivePatterns.fitsInByte(300));
        System.out.println("import module: " + ModuleImports.summary(List.of(LocalDate.of(2026, 12, 23))));
    }
}
