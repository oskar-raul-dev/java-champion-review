package dev.raul.oskar.learning.java.xmltext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.xmltext.CatalogXml.Product;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

class XmltextTest {

    private static final List<Product> PRODUCTS = List.of(
            new Product("CAF-0001", "Café & té <molido>", new BigDecimal("120.00")),
            new Product("TAZ-0001", "Taza", new BigDecimal("85.50")));

    private static byte[] catalog() throws XMLStreamException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        CatalogXml.write(output, PRODUCTS.stream());
        return output.toByteArray();
    }

    private static InputStream stream(String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }

    @Nested
    class Parsers {

        @Test
        void theThreeParsersReadTheSame() throws Exception {
            List<Product> dom = new ArrayList<>();
            List<Product> sax = new ArrayList<>();
            List<Product> stax = new ArrayList<>();
            CatalogXml.readDom(new ByteArrayInputStream(catalog()), dom::add);
            CatalogXml.readSax(new ByteArrayInputStream(catalog()), sax::add);
            CatalogXml.readStax(new ByteArrayInputStream(catalog()), stax::add);
            assertThat(dom).isEqualTo(PRODUCTS);
            assertThat(sax).isEqualTo(PRODUCTS);
            assertThat(stax).isEqualTo(PRODUCTS);
        }

        @Test
        void domNeedsTheWholeFileInMemory(@TempDir Path directory) throws Exception {
            Path file = directory.resolve("catalogo.xml");
            ParserLab.generate(file, 200_000);
            assertThat(Files.size(file)).isGreaterThan(15_000_000);
            // Tres JVM a la vez, cada una con 48 MB de heap
            Process dom = lab("dom", file);
            Process sax = lab("sax", file);
            Process stax = lab("stax", file);
            assertThat(output(stax)).contains("stax: 200000 productos");
            assertThat(output(sax)).contains("sax: 200000 productos");
            assertThat(output(dom)).contains("OutOfMemoryError");
        }

        private static Process lab(String parser, Path file) throws Exception {
            return new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-Xmx48m",
                    "-cp", Path.of(CatalogXml.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString(),
                    ParserLab.class.getName(), parser, file.toString()).redirectErrorStream(true).start();
        }

        private static String output(Process process) throws Exception {
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(process.waitFor(60, TimeUnit.SECONDS)).isTrue();
            return output;
        }

        @Test
        void staxCanStopEarly() throws Exception {
            // El final está roto, pero quien solo quiere el primer producto no llega a leerlo
            XMLStreamReader xml = SafeXml.stax().createXMLStreamReader(
                    new StringReader("<catalog><product sku='CAF-0001'/><product sku='roto'"));
            xml.nextTag();
            xml.nextTag();
            assertThat(xml.getAttributeValue(null, "sku")).isEqualTo("CAF-0001");
            assertThatThrownBy(() -> {
                while (xml.hasNext()) {
                    xml.next();
                }
            }).isInstanceOf(XMLStreamException.class);
        }

        @Test
        void byDefaultDomIgnoresNamespaces() throws Exception {
            String xml = "<t:catalog xmlns:t='urn:tienda'/>";
            Document naive = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream(xml));
            assertThat(naive.getDocumentElement().getLocalName()).isNull();
            assertThat(naive.getElementsByTagNameNS("urn:tienda", "catalog").getLength()).isZero();
            Document aware = SafeXml.dom().newDocumentBuilder().parse(stream(xml));
            assertThat(aware.getElementsByTagNameNS("urn:tienda", "catalog").getLength()).isEqualTo(1);
        }
    }

    @Nested
    class Attacks {

        private static String xxe(Path secret) {
            return "<!DOCTYPE catalog [<!ENTITY robo SYSTEM '" + secret.toUri() + "'>]>"
                    + "<catalog><product sku='CAF-0001'><name>&robo;</name><price>1</price></product></catalog>";
        }

        @Test
        void theDefaultParserReadsFilesForTheAttacker(@TempDir Path directory) throws Exception {
            Path secret = Files.writeString(directory.resolve("secreto.txt"), "clave=1234");
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream(xxe(secret)));
            assertThat(document.getDocumentElement().getTextContent()).contains("clave=1234");

            XMLStreamReader stax = XMLInputFactory.newInstance().createXMLStreamReader(stream(xxe(secret)));
            StringBuilder text = new StringBuilder();
            while (stax.hasNext()) {
                if (stax.next() == XMLStreamReader.CHARACTERS) {
                    text.append(stax.getText());
                }
            }
            assertThat(text).contains("clave=1234");
        }

        @Test
        void theSafeFactoriesRefuse(@TempDir Path directory) throws Exception {
            Path secret = Files.writeString(directory.resolve("secreto.txt"), "clave=1234");
            assertThatThrownBy(() -> CatalogXml.readDom(stream(xxe(secret)), p -> { }))
                    .isInstanceOf(SAXParseException.class).hasMessageContaining("DOCTYPE");
            assertThatThrownBy(() -> CatalogXml.readSax(stream(xxe(secret)), p -> { }))
                    .isInstanceOf(SAXParseException.class).hasMessageContaining("DOCTYPE");
            assertThatThrownBy(() -> CatalogXml.readStax(stream(xxe(secret)), p -> { }))
                    .isInstanceOf(XMLStreamException.class);
        }

        @Test
        void entitiesThatMultiplyHitALimitOfTheJdk() {
            StringBuilder dtd = new StringBuilder("<!DOCTYPE a [<!ENTITY e0 'ja'>");
            for (int i = 1; i <= 9; i++) { // cada una repite diez veces la anterior: mil millones de "ja"
                dtd.append("<!ENTITY e").append(i).append(" '").append(("&e" + (i - 1) + ";").repeat(10)).append("'>");
            }
            String xml = dtd + "]><a>&e9;</a>";
            assertThatThrownBy(() -> DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream(xml)))
                    .isInstanceOf(SAXParseException.class)
                    .hasMessageContaining("entity expansions"); // 64,000 en la JDK 21; 2,500 en la 25
        }
    }

    @Nested
    class Tools {

        @Test
        void theSchemaReportsEveryProblemWithItsLine() throws Exception {
            assertThat(CatalogTools.validate(new String(catalog(), StandardCharsets.UTF_8))).isEmpty();
            List<String> problems = CatalogTools.validate("""
                    <catalog>
                      <product sku="caf-1"><name>Café</name><price>120.00</price></product>
                      <product sku="CAF-0002"><name>Café</name><price>-5</price></product>
                      <product sku="CAF-0002"><price>10</price></product>
                    </catalog>
                    """);
            assertThat(problems).anyMatch(p -> p.startsWith("línea 2") && p.contains("caf-1"))
                    .anyMatch(p -> p.startsWith("línea 3") && p.contains("-5"))
                    .anyMatch(p -> p.startsWith("línea 4") && p.contains("name"))
                    .anyMatch(p -> p.startsWith("línea 4") && p.contains("CAF-0002")); // SKU repetido
        }

        @Test
        void xpathTakesTheValueAsAVariable() throws Exception {
            Document document = SafeXml.dom().newDocumentBuilder().parse(new ByteArrayInputStream(catalog()));
            assertThat(CatalogTools.nameOf(document, "TAZ-0001")).isEqualTo("Taza");
            assertThat(CatalogTools.nameOf(document, "' or '1'='1")).isEmpty(); // pegado en el texto, daría el primero
        }

        @Test
        void xsltSortsAndEscapes() throws Exception {
            assertThat(CatalogTools.toHtml(new String(catalog(), StandardCharsets.UTF_8)))
                    .isEqualTo("<ul><li>Taza: 85.50</li><li>Caf&eacute; &amp; t&eacute; &lt;molido&gt;: 120.00</li></ul>");
        }
    }

    @Nested
    class Languages {

        private static final Locale MEXICO = Locale.of("es", "MX"); // [19]; antes, new Locale("es", "MX")
        private static final BigDecimal TOTAL = new BigDecimal("98765.50");
        private static final LocalDate DUE = LocalDate.of(2027, 1, 15);

        @Test
        void theSameInvoiceInThreeLanguages() {
            assertThat(Invoices.render(MEXICO, "ORD-1", 1, TOTAL, DUE))
                    .containsExactly("Factura ORD-1", "Un artículo", "Paga $98,765.50 antes del 15 de enero de 2027");
            assertThat(Invoices.render(Locale.US, "ORD-1", 0, TOTAL, DUE))
                    .containsExactly("Invoice ORD-1", "No items", "Pay MX$98,765.50 by January 15, 2027");
            // En francés, los miles van con U+202F y la moneda, con U+00A0: espacios que no se parten
            assertThat(Invoices.render(Locale.FRANCE, "ORD-1", 1234, TOTAL, DUE)).containsExactly("Facture ORD-1",
                    "1\u202f234 articles", "Payez 98\u202f765,50\u00a0$MX avant l'échéance du 15 janvier 2027");
        }

        @Test
        void aMissingLanguageUsesTheBaseAndNotTheServers() {
            assertThat(Invoices.render(Locale.JAPAN, "ORD-1", 1, TOTAL, DUE).getFirst()).isEqualTo("Invoice ORD-1");
        }

        @Test
        void oneApostropheSwallowsTheArguments() {
            assertThat(MessageFormat.format("L'article {0}", "café")).isEqualTo("Larticle {0}");
            assertThat(MessageFormat.format("L''article {0}", "café")).isEqualTo("L'article café");
        }

        @Test
        void numbersInAMessageGetThousandsSeparators() {
            assertThat(new MessageFormat("Pedido {0}", Locale.US).format(new Object[] {12345})).isEqualTo("Pedido 12,345");
            assertThat(new MessageFormat("Pedido {0,number,#}", Locale.US).format(new Object[] {12345}))
                    .isEqualTo("Pedido 12345");
        }

        @Test
        void parsingANumberStopsAtTheFirstStrangeCharacter() throws Exception {
            NumberFormat us = NumberFormat.getInstance(Locale.US);
            assertThat(us.parse("120,50")).isEqualTo(12050L); // una coma decimal se toma por separador de miles
            assertThat(us.parse("120abc")).isEqualTo(120L); // y no se queja
            ParsePosition position = new ParsePosition(0);
            us.parse("120abc", position);
            assertThat(position.getIndex()).isEqualTo(3); // la forma de notarlo
            DecimalFormat exact = (DecimalFormat) NumberFormat.getInstance(Locale.GERMANY);
            exact.setParseBigDecimal(true);
            assertThat(exact.parse("1.234,50")).isEqualTo(new BigDecimal("1234.50"));
        }

        @Test
        void compactNumbersRound() {
            NumberFormat english = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
            assertThat(english.format(1_250_000)).isEqualTo("1M"); // sin decimales, por defecto
            english.setMaximumFractionDigits(1);
            assertThat(english.format(1_250_000)).isEqualTo("1.2M"); // HALF_EVEN
        }

        @Test
        void localeDataIsNotAlwaysWhatYouExpect() {
            NumberFormat spanish = NumberFormat.getCompactNumberInstance(Locale.of("es"), NumberFormat.Style.LONG);
            assertThat(spanish.format(2_000_000)).isEqualTo("2 millones");
            // Con es_MX, el JDK (medido en 21 y 25) se queda en miles: "2000 k"
            NumberFormat mexican = NumberFormat.getCompactNumberInstance(MEXICO, NumberFormat.Style.SHORT);
            assertThat(mexican.format(2_000_000)).isEqualTo("2000\u00a0k");
        }

        @Test
        void upperCaseDependsOnTheLanguage() {
            assertThat("title".toUpperCase(Locale.of("tr"))).isEqualTo("TİTLE"); // la i turca conserva el punto
            assertThat("title".toUpperCase(Locale.ROOT)).isEqualTo("TITLE");
        }
    }

    @Nested
    class Characters {

        private static final String FAMILY = "👨‍👩‍👧‍👦";

        @Test
        void oneCharacterCanBeElevenChars() {
            assertThat(FAMILY).hasSize(11);
            assertThat(FAMILY.codePointCount(0, FAMILY.length())).isEqualTo(7); // cuatro personas y tres uniones
            assertThat(Unicode.graphemes(FAMILY)).containsExactly(FAMILY); // desde [20]; antes salían varios
            assertThat(Unicode.graphemes("cafe\u0301")).containsExactly("c", "a", "f", "e\u0301");
        }

        @Test
        void equalOnScreenDifferentInMemory() {
            String composed = "café";
            String decomposed = "cafe\u0301"; // así llegan algunos nombres de archivo de macOS
            assertThat(composed).isNotEqualTo(decomposed);
            assertThat(Unicode.sameText(composed, decomposed)).isTrue();
        }

        @Test
        void sortedIsNotAlphabetical() {
            List<String> words = List.of("zorro", "ñandú", "nube", "ábaco", "oso");
            assertThat(words.stream().sorted()).containsExactly("nube", "oso", "zorro", "ábaco", "ñandú");
            assertThat(Unicode.sort(words, Locale.of("es"))).containsExactly("ábaco", "nube", "ñandú", "oso", "zorro");
            assertThat(Unicode.looksEqual("cafe", "CAFÉ", Locale.of("es"))).isTrue();
            assertThat(Unicode.looksEqual("ano", "año", Locale.of("es"))).isFalse(); // en español, ñ es otra letra
            assertThat(Unicode.looksEqual("ano", "año", Locale.ENGLISH)).isTrue();
        }

        @Test
        void readingWithTheWrongCharset(@TempDir Path directory) throws Exception {
            assertThat(Charset.defaultCharset()).isEqualTo(StandardCharsets.UTF_8); // siempre, desde [18]
            byte[] utf8 = "café".getBytes(StandardCharsets.UTF_8);
            assertThat(HexFormat.ofDelimiter(" ").formatHex(utf8)).isEqualTo("63 61 66 c3 a9");
            assertThat(new String(utf8, StandardCharsets.ISO_8859_1)).isEqualTo("cafÃ©");

            byte[] latin1 = "café".getBytes(StandardCharsets.ISO_8859_1);
            assertThat(new String(latin1, StandardCharsets.UTF_8)).isEqualTo("caf\uFFFD"); // pierde la letra y no avisa
            Path file = Files.write(directory.resolve("latin1.txt"), latin1);
            assertThatThrownBy(() -> Files.readString(file)).isInstanceOf(MalformedInputException.class); // esta sí
        }

        @Test
        void xmlDeclaresItsOwnEncoding() throws Exception {
            byte[] latin1 = "<?xml version='1.0' encoding='ISO-8859-1'?><a>café</a>".getBytes(StandardCharsets.ISO_8859_1);
            // Bytes: el parser lee la declaración y acierta
            assertThat(SafeXml.dom().newDocumentBuilder().parse(new ByteArrayInputStream(latin1))
                    .getDocumentElement().getTextContent()).isEqualTo("café");
            // Reader: ya decidiste tú, y la declaración se ignora
            assertThat(SafeXml.dom().newDocumentBuilder()
                    .parse(new InputSource(new StringReader(new String(latin1, StandardCharsets.UTF_8))))
                    .getDocumentElement().getTextContent()).isEqualTo("caf\uFFFD");
        }
    }
}
