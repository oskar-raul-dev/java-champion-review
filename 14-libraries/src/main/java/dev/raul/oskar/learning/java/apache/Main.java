package dev.raul.oskar.learning.java.apache;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.commons.io.FileUtils;

/** Recorrido de la lección {@code apache}: un CSV que acaba en Excel y PDF, y un buscador sobre los dos. */
public final class Main {

    private static final String CSV = """
            sku,name,price
            CAF-0001,"Café de Chiapas, molido",120.00
            CAF-0002,Cafés de Veracruz,99.50
            TAZ-0001,"Taza ""clásica""\",85.00
            """;

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        List<Catalog.Product> products = Catalog.read(new ByteArrayInputStream(CSV.getBytes(StandardCharsets.UTF_8)));
        products.forEach(System.out::println);
        System.out.println("¿Quisiste decir…? " + Texts.suggest("CAF-001", products.stream().map(Catalog.Product::sku).toList()));

        Path directory = Files.createTempDirectory("apache");
        try (SearchIndex index = new SearchIndex()) {
            Path sheet = directory.resolve("catalogo.xlsx");
            Path letter = directory.resolve("carta.pdf");
            Documents.spreadsheet(sheet, products);
            Documents.pdf(letter, List.of("Estimada Ana:", "Su taza llega el lunes."));
            for (Path file : List.of(sheet, letter)) {
                System.out.println(file.getFileName() + " → " + Documents.type(file));
                index.put(file.getFileName().toString(), Documents.text(file));
            }
            index.commit();
            System.out.println("\"tazas\": " + index.search("tazas", 10));
            System.out.println("\"cafe chiapas\": " + index.search("café chiapas", 10));
            System.out.println("términos: " + index.terms());
        } finally {
            FileUtils.deleteDirectory(directory.toFile());
        }
    }
}
