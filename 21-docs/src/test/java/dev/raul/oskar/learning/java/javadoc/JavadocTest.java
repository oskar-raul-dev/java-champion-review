package dev.raul.oskar.learning.java.javadoc;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.spi.ToolProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

/** La herramienta javadoc corrida en el mismo proceso ({@code ToolProvider}) sobre la lección y sobre fuentes de prueba. */
class JavadocTest {

    static final Path SOURCES = Path.of("src/main/java");
    static final String PACKAGE = "dev.raul.oskar.learning.java.javadoc";

    /** El resultado de una corrida de javadoc. */
    record Run(int status, String output) {
    }

    static Run javadoc(String... args) {
        StringWriter out = new StringWriter();
        PrintWriter writer = new PrintWriter(out);
        int status = ToolProvider.findFirst("javadoc").orElseThrow().run(writer, writer, args);
        writer.flush();
        return new Run(status, out.toString());
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class TheLessonApi {

        Path html;
        Run run;

        @BeforeAll
        void generate(@TempDir Path out) throws IOException {
            html = out;
            Path elementList = Files.createDirectories(out.resolve("../jdk-element-list-" + System.nanoTime()));
            Files.writeString(elementList.resolve("element-list"), "module:java.base\njava.lang\njava.util\n");
            List<String> args = new ArrayList<>(List.of("-d", out.toString(), "--source-path", SOURCES.toString(),
                    "-Xdoclint:all", "-quiet",
                    // las etiquetas que usa el JDK no son estándar: hay que declararlas
                    "-tag", "apiNote:a:API Note:", "-tag", "implSpec:a:Implementation Requirements:",
                    "-tag", "implNote:a:Implementation Note:",
                    "-taglet", JavaVersionTaglet.class.getName(), "-tagletpath", "target/classes",
                    "--add-stylesheet", "src/test/resources/javadoc/tienda.css",
                    "-linkoffline", "https://docs.oracle.com/en/java/javase/21/docs/api/", elementList.toString(),
                    "-doctitle", "La Tienda", PACKAGE));
            run = javadoc(args.toArray(String[]::new));
        }

        private String page(String name) throws IOException {
            return Files.readString(html.resolve(PACKAGE.replace('.', '/')).resolve(name));
        }

        @Test
        void itGeneratesTheSiteWithoutDoclintWarnings() {
            assertThat(run.status()).as(run.output()).isZero();
            assertThat(run.output()).doesNotContain("warning").doesNotContain("error");
            assertThat(html.resolve("index.html")).exists();
            assertThat(html.resolve("search.html")).exists(); // la búsqueda integrada
        }

        @Test
        void tagsBecomeSections() throws IOException {
            String catalog = page("Catalog.html");
            assertThat(catalog).contains("API Note:", "Implementation Requirements:", "Implementation Note:")
                    .contains("Consulta precios por SKU y los convierte con IVA.") // el @summary
                    .contains("Deprecated, for removal: This API element is subject to removal in a future version.");
            assertThat(page("Price.html")).contains("Record Components:")                     // @param del record
                    .contains("<span id=\"param-cents\">cents</span></code> - el monto en centavos");
        }

        @Test
        void snippetsAreHighlightedAndLinked() throws IOException {
            String catalog = page("Catalog.html");
            assertThat(catalog).contains("class=\"snippet\"")
                    .contains("<span class=\"bold\">withVat</span>")                  // @highlight del fragmento en línea
                    .contains("Catalog catalog = new Catalog(Map.of(\"TAZ-0001\"");  // la región "uso" del archivo externo
            assertThat(catalog).doesNotContain("@start region");                    // las marcas no se publican
        }

        @Test
        void theCustomTagletAndStylesheetAreApplied() throws IOException {
            assertThat(page("Catalog.html")).contains("<span class=\"java-badge\">Java 21+</span>");
            // copiada a la raíz del sitio en 21; en 25, a resource-files/
            Path css = Files.exists(html.resolve("tienda.css")) ? html.resolve("tienda.css") : html.resolve("resource-files/tienda.css");
            assertThat(Files.readString(css)).contains(".java-badge");
            assertThat(page("Catalog.html")).contains("tienda.css");                            // …y enlazada en cada página
        }

        @Test
        void jdkTypesLinkToTheOfficialDocs() throws IOException {
            assertThat(page("Catalog.html"))
                    .contains("https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html");
        }
    }

    @Nested
    class Doclint {

        private Path source(Path dir, String code) throws IOException {
            Path file = Files.createDirectories(dir.resolve("src/tienda")).resolve("Mal.java");
            Files.writeString(file, code);
            return dir.resolve("src");
        }

        @Test
        void missingParamsAndBadHtmlAreReported(@TempDir Path tmp) throws IOException {
            Path src = source(tmp, """
                    package tienda;
                    /** Una clase con errores de documentación. */
                    public class Mal {
                        /** Suma <b>sin cerrar. */
                        public int suma(int a, int b) { return a + b; }
                    }
                    """);
            Run run = javadoc("-d", tmp.resolve("out").toString(), "--source-path", src.toString(), "-Xdoclint:all", "tienda");
            assertThat(run.output()).contains("no @param for a").contains("no @return").contains("element not closed: b");
        }

        @Test
        void aSnippetWithAnUnknownRegionFails(@TempDir Path tmp) throws IOException {
            Path src = source(tmp, """
                    package tienda;
                    /**
                     * Ejemplo roto:
                     * {@snippet file="Ejemplo.java" region="no-existe"}
                     */
                    public class Mal {
                    }
                    """);
            Path snippets = Files.createDirectories(src.resolve("tienda/snippet-files"));
            Files.writeString(snippets.resolve("Ejemplo.java"), "class Ejemplo { /* @start region=\"otra\" */ int x; /* @end */ }");
            Run run = javadoc("-d", tmp.resolve("out").toString(), "--source-path", src.toString(), "tienda");
            assertThat(run.status()).isNotZero();
            assertThat(run.output()).contains("region not found: \"no-existe\""); // el ejemplo desactualizado no llega al HTML
        }
    }

    @Nested
    class CustomDoclet {

        @Test
        void itReportsUndocumentedPublicMembers(@TempDir Path tmp) throws IOException {
            Path src = Files.createDirectories(tmp.resolve("src/tienda"));
            Files.writeString(src.resolve("Medio.java"), """
                    package tienda;
                    /** Documentada. */
                    public class Medio {
                        /** Documentado. */
                        public Medio() {}
                        /** Documentado. @return uno */
                        public int uno() { return 1; }
                        public int dos() { return 2; }
                    }
                    """);
            Path report = tmp.resolve("cobertura.txt");
            Run run = javadoc("-doclet", CoverageDoclet.class.getName(), "-docletpath", "target/classes",
                    "-out", report.toString(), "--source-path", tmp.resolve("src").toString(), "tienda");
            assertThat(run.status()).as(run.output()).isZero();
            assertThat(Files.readString(report)).contains("documentados: 3 de 4").contains("sin comentario: Medio#dos()");
        }
    }
}
