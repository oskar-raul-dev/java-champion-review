package dev.raul.oskar.learning.java.apache;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;

/** El catálogo en CSV con commons-csv: comas, comillas y saltos de línea dentro de un campo, y el BOM de Excel. */
public final class Catalog {

    private static final CSVFormat FORMAT = CSVFormat.RFC4180.builder().setHeader("sku", "name", "price")
            .setSkipHeaderRecord(true).get();

    private Catalog() {
    }

    public record Product(String sku, String name, BigDecimal price) {
    }

    /** @throws IllegalArgumentException con la línea del archivo si un precio no es válido */
    public static List<Product> read(InputStream in) throws IOException {
        // Excel escribe un BOM al inicio; sin quitarlo, la primera columna se llamaría "\uFEFFsku"
        try (Reader reader = new InputStreamReader(BOMInputStream.builder().setInputStream(in).get(), StandardCharsets.UTF_8);
                var parser = FORMAT.builder().setHeader().get().parse(reader)) {
            return parser.stream().map(r -> product(r, parser.getCurrentLineNumber())).toList();
        }
    }

    private static Product product(CSVRecord row, long line) {
        try {
            return new Product(row.get("sku"), row.get("name"), new BigDecimal(row.get("price")));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Línea " + line + ": precio inválido \"" + row.get("price") + '"', e);
        }
    }

    public static String write(List<Product> products) throws IOException {
        StringBuilder out = new StringBuilder();
        try (CSVPrinter printer = new CSVPrinter(out, FORMAT.builder().setSkipHeaderRecord(false).get())) {
            for (Product p : products) {
                printer.printRecord(p.sku(), p.name(), p.price());
            }
        }
        return out.toString();
    }
}
