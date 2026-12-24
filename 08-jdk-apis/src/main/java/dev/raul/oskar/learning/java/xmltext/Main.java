package dev.raul.oskar.learning.java.xmltext;

import dev.raul.oskar.learning.java.xmltext.CatalogXml.Product;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Recorrido de la lección {@code xmltext}: un catálogo XML validado y transformado, y una factura en tres idiomas. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CatalogXml.write(output, Stream.of(
                new Product("CAF-0001", "Café & té", new BigDecimal("120.00")),
                new Product("TAZ-0001", "Taza <azul>", new BigDecimal("85.50"))));
        String xml = output.toString(StandardCharsets.UTF_8);
        System.out.println(xml);
        CatalogXml.readStax(new ByteArrayInputStream(output.toByteArray()), System.out::println);
        System.out.println("Problemas: " + CatalogTools.validate(xml.replace("85.50", "-1")));
        System.out.println("HTML: " + CatalogTools.toHtml(xml));

        for (Locale locale : List.of(Locale.of("es", "MX"), Locale.FRANCE, Locale.US)) {
            System.out.println(locale + ": " + Invoices.render(locale, "ORD-00000001", 1234,
                    new BigDecimal("98765.50"), LocalDate.of(2027, 1, 15)));
        }

        System.out.println("👨‍👩‍👧‍👦 tiene " + "👨‍👩‍👧‍👦".length() + " char y " + Unicode.graphemes("👨‍👩‍👧‍👦").size() + " carácter");
        List<String> words = List.of("zorro", "ñandú", "nube", "ábaco", "Nube", "oso");
        System.out.println("sorted(): " + words.stream().sorted().toList());
        System.out.println("Collator: " + Unicode.sort(words, Locale.of("es")));
    }
}
