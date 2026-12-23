package dev.raul.oskar.learning.java.annotationprocessing.processor;

import java.util.List;
import java.util.Map;

/** Recorrido del módulo {@code processor}: qué escribe {@link BuilderProcessor} y cómo se ve su error. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        MemoryCompilation good = compile("record Product(String sku, long cents, java.util.List<String> tags) {}");
        System.out.println("--- ProductBuilder.java, generado al compilar ---");
        System.out.println(good.text("ProductBuilder.java"));
        System.out.println("--- El mismo procesador, sobre una clase ---");
        System.out.println(compile("class Product {}").errors());
    }

    private static MemoryCompilation compile(String declaration) {
        String source = "@" + GenerateBuilder.class.getName() + " " + declaration;
        return MemoryCompilation.compile(Map.of("Product", source), List.of(new BuilderProcessor()));
    }
}
