package dev.raul.oskar.learning.java.xmltext;

import dev.raul.oskar.learning.java.xmltext.CatalogXml.Product;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/** Lee un catálogo grande con el parser que se le diga; se corre en otra JVM con poco heap. */
public final class ParserLab {

    private ParserLab() {
    }

    public static void generate(Path file, int products) throws Exception {
        try (OutputStream output = new BufferedOutputStream(Files.newOutputStream(file))) {
            CatalogXml.write(output, IntStream.range(0, products).mapToObj(i -> new Product(
                    "CAF-%04d".formatted(i % 10_000), "Café número " + i, BigDecimal.valueOf(10_000 + i % 500, 2))));
        }
    }

    /** args: {@code dom|sax|stax archivo}. */
    public static void main(String[] args) throws Exception {
        AtomicInteger count = new AtomicInteger();
        long start = System.nanoTime();
        try (InputStream input = new BufferedInputStream(Files.newInputStream(Path.of(args[1])))) {
            switch (args[0]) {
                case "dom" -> CatalogXml.readDom(input, product -> count.incrementAndGet());
                case "sax" -> CatalogXml.readSax(input, product -> count.incrementAndGet());
                case "stax" -> CatalogXml.readStax(input, product -> count.incrementAndGet());
                default -> throw new IllegalArgumentException(args[0]);
            }
        }
        System.out.println(args[0] + ": " + count + " productos en " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
