package dev.raul.oskar.learning.java.apache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import com.sun.net.httpserver.HttpServer;
import dev.raul.oskar.learning.java.apache.Catalog.Product;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.commons.cli.MissingOptionException;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.UnrecognizedOptionException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.codec.language.Soundex;
import org.apache.commons.collections4.multiset.HashMultiSet;
import org.apache.commons.collections4.bidimap.DualHashBidiMap;
import org.apache.commons.collections4.functors.InvokerTransformer;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;
import org.apache.commons.dbcp2.BasicDataSource;
import org.apache.commons.io.input.Tailer;
import org.apache.commons.io.input.TailerListenerAdapter;
import org.apache.commons.io.monitor.FileAlterationListenerAdaptor;
import org.apache.commons.io.monitor.FileAlterationObserver;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.apache.commons.text.StringSubstitutor;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.ConnectionRequestTimeoutException;
import org.apache.hc.core5.util.Timeout;
import org.apache.lucene.analysis.es.SpanishAnalyzer;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApacheTest {

    private static final List<Product> PRODUCTS = List.of(
            new Product("CAF-0001", "Café de Chiapas, molido", new BigDecimal("120.00")),
            new Product("TAZ-0001", "Taza \"clásica\"\nazul", new BigDecimal("85.50")));

    @Nested
    class Text {

        @Test
        void stringUtilsAcceptsNull() {
            assertThat(StringUtils.isBlank(null)).isTrue(); // null.isBlank() [11] sería una NPE
            assertThat(StringUtils.abbreviate("Café de Chiapas", 9)).isEqualTo("Café d...");
            assertThat(Texts.slug("  Café   de Olla ")).isEqualTo("cafe-de-olla");
            assertThat(Texts.slug(null)).isEmpty();
        }

        @Test
        void isNumericDoesNotMeanParsable() {
            assertThat(StringUtils.isNumeric("-12")).isFalse();
            assertThat(StringUtils.isNumeric("99999999999")).isTrue(); // y no cabe en un int
            assertThatThrownBy(() -> Integer.parseInt("99999999999")).isInstanceOf(NumberFormatException.class);
            assertThat(NumberUtils.toInt("99999999999", -1)).isEqualTo(-1);
        }

        @Test
        void reflectionToStringPrintsSecrets() {
            class Login {
                @SuppressWarnings("unused")
                private final String password = "hunter2";
            }
            assertThat(ToStringBuilder.reflectionToString(new Login())).contains("password=hunter2"); // directo al log
        }

        @Test
        void suggestionsUseEditDistance() {
            assertThat(Texts.suggest("CAF-001", List.of("TAZ-0001", "CAF-0001"))).contains("CAF-0001");
            assertThat(Texts.suggest("zzz", List.of("CAF-0001"))).isEmpty();
        }

        @Test
        void theInterpolatorReadsMoreThanYourVariables(@TempDir Path dir) throws IOException {
            assertThat(Texts.fill("Hola, ${name}", Map.of("name", "Ana"))).isEqualTo("Hola, Ana");
            assertThatThrownBy(() -> Texts.fill("${falta}", Map.of())).isInstanceOf(IllegalArgumentException.class);
            Path secret = Files.writeString(dir.resolve("secret.txt"), "clave");
            StringSubstitutor open = StringSubstitutor.createInterpolator();
            assertThat(open.replace("${file:UTF-8:" + secret + "}")).isEqualTo("clave"); // con texto de un usuario, una fuga
            // Text4Shell (CVE-2022-42889): hasta 1.9 esto corría código; desde 1.10 no se interpreta
            assertThat(open.replace("${script:javascript:1+1}")).isEqualTo("${script:javascript:1+1}");
        }

        @Test
        void codecsAndTheirJdkEquivalents() throws Exception {
            byte[] data = "tienda".getBytes(StandardCharsets.UTF_8);
            String jdk = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data)); // [17]
            assertThat(DigestUtils.sha256Hex(data)).isEqualTo(jdk);
            assertThat(Hex.decodeHex("cafe")).containsExactly(0xCA, 0xFE);
            assertThat(new Soundex().encode("Robert")).isEqualTo(new Soundex().encode("Rupert")).isEqualTo("R163"); // inglés
        }
    }

    @Nested
    class FilesAndFormats {

        @Test
        void csvSurvivesCommasQuotesAndNewlines() throws IOException {
            String csv = Catalog.write(PRODUCTS);
            assertThat(csv.lines().count()).isEqualTo(4); // 3 registros en 4 líneas: split("\n") y split(",") no bastan
            byte[] fromExcel = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
            assertThat(Catalog.read(new ByteArrayInputStream(fromExcel))).isEqualTo(PRODUCTS);
        }

        @Test
        void aBadPriceSaysItsLine() {
            byte[] csv = "sku,name,price\nA,a,1\nB,b,\"1,5\"\n".getBytes(StandardCharsets.UTF_8);
            assertThatThrownBy(() -> Catalog.read(new ByteArrayInputStream(csv))).hasMessage("Línea 3: precio inválido \"1,5\"");
        }

        @Test
        void aTarCannotEscapeItsDirectoryNorGrowWithoutLimit(@TempDir Path dir) throws IOException {
            Path good = dir.resolve("good.tar.gz");
            Archives.tarGz(good, Map.of("docs/a.txt", "hola"));
            Archives.extract(good, dir.resolve("out"), 100);
            assertThat(dir.resolve("out/docs/a.txt")).hasContent("hola");

            Path evil = dir.resolve("evil.tar.gz");
            Archives.tarGz(evil, Map.of("../../evil.txt", "x"));
            assertThatIOException().isThrownBy(() -> Archives.extract(evil, dir.resolve("a/b"), 100));
            assertThat(dir.resolve("evil.txt")).doesNotExist();

            Path bomb = dir.resolve("bomb.tar.gz");
            Archives.tarGz(bomb, Map.of("zeros", "0".repeat(1_000_000)));
            assertThat(Files.size(bomb)).isLessThan(5_000);
            assertThatIOException().isThrownBy(() -> Archives.extract(bomb, dir.resolve("c"), 1_000)).withMessageContaining("1000");
        }

        @Test
        void aTailerFollowsAFileThatGrows(@TempDir Path dir) throws Exception {
            Path log = Files.writeString(dir.resolve("app.log"), "vieja\n");
            BlockingQueue<String> lines = new LinkedBlockingQueue<>();
            try (Tailer tailer = Tailer.builder().setPath(log).setDelayDuration(Duration.ofMillis(20))
                    .setTailerListener(new TailerListenerAdapter() {
                        @Override
                        public void handle(String line) {
                            lines.add(line);
                        }
                    }).get()) {
                assertThat(tailer.getDelayDuration()).isEqualTo(Duration.ofMillis(20)); // revisa cada 20 ms, no escucha eventos
                assertThat(lines.poll(5, TimeUnit.SECONDS)).isEqualTo("vieja");
                Files.writeString(log, "nueva\n", java.nio.file.StandardOpenOption.APPEND);
                assertThat(lines.poll(5, TimeUnit.SECONDS)).isEqualTo("nueva");
            }
        }

        @Test
        void anObserverComparesTwoSnapshots(@TempDir Path dir) throws Exception {
            List<String> events = new ArrayList<>();
            FileAlterationObserver observer = FileAlterationObserver.builder().setPath(dir).get();
            observer.addListener(new FileAlterationListenerAdaptor() {
                @Override
                public void onFileCreate(File file) {
                    events.add("+" + file.getName());
                }

                @Override
                public void onFileDelete(File file) {
                    events.add("-" + file.getName());
                }
            });
            observer.initialize();
            Path file = Files.writeString(dir.resolve("a.csv"), "x");
            observer.checkAndNotify(); // FileAlterationMonitor hace esto cada tantos segundos, en su hilo
            Files.delete(file);
            observer.checkAndNotify();
            assertThat(events).containsExactly("+a.csv", "-a.csv");
            observer.destroy();
        }

        @Test
        void commandLineArgumentsBecomeARecord() throws Exception {
            assertThat(ReportOptions.parse("--input", "c.csv", "-t", "3", "-v")).isEqualTo(new ReportOptions(Path.of("c.csv"), 3, true));
            assertThatThrownBy(() -> ReportOptions.parse("-v")).isInstanceOf(MissingOptionException.class);
            assertThatThrownBy(() -> ReportOptions.parse("-i", "x", "--otra")).isInstanceOf(UnrecognizedOptionException.class);
            assertThatThrownBy(() -> ReportOptions.parse("-i", "x", "-t", "tres")).isInstanceOf(ParseException.class);
        }
    }

    @Nested
    class CollectionsAndMath {

        @Test
        void collectionsTheJdkDoesNotHave() {
            ArrayListValuedHashMap<String, String> byCategory = new ArrayListValuedHashMap<>();
            byCategory.put("CAF", "CAF-0001");
            byCategory.put("CAF", "CAF-0002");
            assertThat(byCategory.get("CAF")).hasSize(2);
            assertThat(byCategory.get("nada")).isEmpty(); // no null

            HashMultiSet<String> sold = new HashMultiSet<>();
            sold.add("CAF-0001", 3);
            assertThat(sold.getCount("CAF-0001")).isEqualTo(3);

            DualHashBidiMap<String, Integer> ids = new DualHashBidiMap<>(Map.of("ana", 1));
            ids.put("luis", 1); // el valor también es único: se lleva a "ana"
            assertThat(ids).containsOnlyKeys("luis");
            assertThat(ids.getKey(1)).isEqualTo("luis");
        }

        @Test
        void theGadgetOf2015IsNoLongerSerializable() {
            InvokerTransformer<Object, String> gadget = new InvokerTransformer<>("toString", null, null);
            assertThat(gadget.transform(42)).isEqualTo("42"); // llama por reflexión al método que le digan
            assertThatThrownBy(() -> new ObjectOutputStream(new ByteArrayOutputStream()).writeObject(gadget))
                    .isInstanceOf(NotSerializableException.class);
        }

        @Test
        void guavaImmutableListIsATypeNotAWrapper() {
            List<String> source = new ArrayList<>(List.of("a"));
            List<String> view = Collections.unmodifiableList(source);
            ImmutableList<String> copy = ImmutableList.copyOf(source);
            source.add("b");
            assertThat(view).hasSize(2);
            assertThat(copy).hasSize(1);
            assertThat(ImmutableList.copyOf(copy)).isSameAs(copy); // ya es inmutable: no copia
        }

        @Test
        void aLoadingCacheLoadsOncePerKeyAndEvicts() {
            AtomicInteger loads = new AtomicInteger();
            LoadingCache<String, String> cache = CacheBuilder.newBuilder().maximumSize(2).concurrencyLevel(1)
                    .build(CacheLoader.from(sku -> sku + "#" + loads.incrementAndGet()));
            assertThat(cache.getUnchecked("A")).isEqualTo("A#1").isEqualTo(cache.getUnchecked("A"));
            cache.getUnchecked("B");
            cache.getUnchecked("C");
            assertThat(cache.size()).isEqualTo(2);
            assertThat(cache.asMap()).doesNotContainKey("A"); // la menos usada
        }

        @Test
        void theAverageHidesTheTail() {
            DescriptiveStatistics latency = new DescriptiveStatistics();
            for (int i = 0; i < 98; i++) {
                latency.addValue(10);
            }
            latency.addValue(2_000);
            latency.addValue(2_000);
            assertThat(latency.getMean()).isBetween(49.0, 50.0);
            assertThat(latency.getPercentile(50)).isEqualTo(10);
            assertThat(latency.getPercentile(99)).isEqualTo(2_000); // LongSummaryStatistics no tiene percentiles

            SimpleRegression line = new SimpleRegression();
            line.addData(new double[][] {{1, 3}, {2, 5}, {3, 7}});
            assertThat(line.predict(10)).isCloseTo(21, org.assertj.core.data.Offset.offset(1e-9));
        }
    }

    @Nested
    class Pools {

        @Test
        void objectsAreReusedCleanedAndReplacedWhenBroken() throws Exception {
            try (TerminalPool pool = new TerminalPool(2, Duration.ofMillis(50))) {
                TerminalPool.Terminal first = pool.borrow();
                assertThat(first.charge("ana", 100)).isEqualTo("T1 cobró 100 a ana");
                pool.giveBack(first);
                TerminalPool.Terminal again = pool.borrow();
                assertThat(again).isSameAs(first);
                assertThat(again.customer()).isNull(); // passivateObject borró el estado
                again.breakDown();
                pool.giveBack(again);
                assertThat(pool.borrow().id()).isEqualTo(2); // testOnBorrow descartó la rota
            }
        }

        @Test
        void anExhaustedPoolFailsAfterMaxWait() throws Exception {
            try (TerminalPool pool = new TerminalPool(1, Duration.ofMillis(50))) {
                pool.borrow(); // y nadie la devuelve
                assertThatThrownBy(pool::borrow).isInstanceOf(NoSuchElementException.class);
            }
        }

        @Test
        void aConnectionLeakExhaustsDbcp() throws SQLException {
            try (BasicDataSource source = new BasicDataSource()) {
                source.setUrl("jdbc:h2:mem:pool");
                source.setMaxTotal(1);
                source.setMaxWait(Duration.ofMillis(50));
                try (Connection connection = source.getConnection()) {
                    assertThat(connection.isValid(1)).isTrue();
                }
                Connection leaked = source.getConnection(); // la misma física: close() la devolvió al pool
                assertThat(source.getNumActive()).isEqualTo(1);
                assertThatThrownBy(source::getConnection).isInstanceOf(SQLException.class).hasMessageContaining("Timeout");
                leaked.close();
            }
        }
    }

    @Nested
    class Http {

        private final Set<InetSocketAddress> clients = ConcurrentHashMap.newKeySet();
        private HttpServer server;
        private URI uri;

        @BeforeEach
        void start() throws IOException {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", exchange -> {
                clients.add(exchange.getRemoteAddress()); // un puerto de origen por conexión
                byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                try (var out = exchange.getResponseBody()) {
                    out.write(body);
                }
            });
            server.start();
            uri = URI.create("http://localhost:" + server.getAddress().getPort() + "/");
        }

        @AfterEach
        void stop() {
            server.stop(0);
        }

        @Test
        void bothClientsReuseTheConnection() throws Exception {
            try (CloseableHttpClient apache = HttpClients.createDefault()) {
                for (int i = 0; i < 3; i++) {
                    // con un handler, la conexión vuelve al pool aunque leer el cuerpo falle
                    String body = apache.execute(new HttpGet(uri),
                            r -> new String(r.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8));
                    assertThat(body).isEqualTo("ok");
                }
            }
            assertThat(clients).hasSize(1);
            try (HttpClient jdk = HttpClient.newHttpClient()) { // AutoCloseable desde [21]
                for (int i = 0; i < 3; i++) {
                    assertThat(jdk.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString()).body()).isEqualTo("ok");
                }
            }
            assertThat(clients).hasSize(2);
        }

        @Test
        void aResponseLeftOpenKeepsItsConnection() throws Exception {
            var pool = PoolingHttpClientConnectionManagerBuilder.create().setMaxConnPerRoute(1).build();
            RequestConfig config = RequestConfig.custom().setConnectionRequestTimeout(Timeout.ofMilliseconds(100)).build();
            try (CloseableHttpClient client = HttpClients.custom().setConnectionManager(pool).setDefaultRequestConfig(config).build()) {
                try (var open = client.executeOpen(null, new HttpGet(uri), null)) {
                    assertThat(open.getCode()).isEqualTo(200);
                    assertThat(pool.getTotalStats().getLeased()).isEqualTo(1);
                    assertThatThrownBy(() -> client.execute(new HttpGet(uri), r -> null))
                            .isInstanceOf(ConnectionRequestTimeoutException.class); // no es el servidor: es nuestro pool
                }
                assertThat(pool.getTotalStats().getLeased()).isZero();
            }
        }
    }

    @Nested
    class DocumentsAndSearch {

        @Test
        void aSpreadsheetKeepsNumbersAndFormulas(@TempDir Path dir) throws IOException {
            Path file = dir.resolve("catalogo.xlsx");
            Documents.spreadsheet(file, PRODUCTS);
            try (Workbook book = WorkbookFactory.create(file.toFile(), null, true)) {
                Cell total = book.getSheetAt(0).getRow(2).getCell(2);
                assertThat(total.getCellType()).isEqualTo(CellType.FORMULA);
                assertThat(total.getCellFormula()).isEqualTo("SUM(C1:C2)");
                assertThat(total.getNumericCellValue()).isEqualTo(205.5); // el valor en caché, ya evaluado
            }
        }

        @Test
        void aPdfRoundTripAndTheLimitsOfItsBasicFonts(@TempDir Path dir) throws IOException {
            Path file = dir.resolve("carta.pdf");
            Documents.pdf(file, List.of("Su café llega mañana", "Total: 120.00"));
            assertThat(Documents.text(file)).contains("Su café llega mañana", "Total: 120.00");
            assertThatThrownBy(() -> Documents.pdf(file, List.of("日本")))
                    .isInstanceOf(IllegalArgumentException.class); // las 14 fuentes básicas no traen esos caracteres
        }

        @Test
        void tikaLooksAtTheContentNotTheExtension(@TempDir Path dir) throws IOException {
            Path fake = dir.resolve("foto.jpg");
            Documents.pdf(fake, List.of("hola"));
            assertThat(Documents.type(fake)).isEqualTo("application/pdf");
            assertThat(Files.probeContentType(fake)).isEqualTo("image/jpeg"); // el JDK se fía del nombre
        }

        @Test
        void parseToStringCutsLongTextsInSilence(@TempDir Path dir) throws IOException {
            Path file = Files.writeString(dir.resolve("largo.txt"), "palabra ".repeat(20_000)); // 160,000 caracteres
            assertThat(Documents.textLimit()).isEqualTo(100_000);
            assertThat(Documents.text(file).length()).isLessThanOrEqualTo(100_001);
        }

        @Test
        void theAnalyzerDecidesWhatCanBeFound() throws IOException {
            try (SearchIndex index = new SearchIndex()) {
                assertThat(index.analyze("Los cafés de la montaña")).containsExactly("cafe", "montana");
                assertThat(index.analyze("café Cafés CAFE")).containsOnly("cafe");
                index.put("a", "Cafés tostados de Chiapas");
                index.put("b", "Taza de barro");
                index.commit();
                assertThat(index.search("café", 10)).extracting(SearchIndex.Hit::id).containsExactly("a");
                assertThat(index.search("tosta*", 10)).isEmpty(); // el * se escapó: no es un comodín
                assertThat(index.terms()).hasSize(5).doesNotContainKey("de");
            }
        }

        @Test
        void theStockSpanishAnalyzerSplitsSingularAndPlural() throws IOException {
            try (SearchIndex index = new SearchIndex(new SpanishAnalyzer())) {
                assertThat(index.analyze("café cafés")).containsExactly("café", "caf");
                index.put("a", "Cafés de Chiapas");
                index.commit();
                assertThat(index.search("café", 10)).isEmpty(); // está en el índice, pero con otra forma
                assertThat(index.search("cafés", 10)).hasSize(1);
            }
        }

        @Test
        void bm25PrefersRareTermsAndShortDocuments() throws IOException {
            try (SearchIndex index = new SearchIndex()) {
                index.put("corto", "café molido");
                index.put("largo", "café con una descripción larguísima sobre su origen, su altura y su proceso");
                index.put("otro", "taza");
                index.commit();
                List<SearchIndex.Hit> hits = index.search("café", 10);
                assertThat(hits).extracting(SearchIndex.Hit::id).containsExactly("corto", "largo");
                assertThat(index.explain("café", "corto")).contains("idf", "tf");
            }
        }

        @Test
        void writesAreInvisibleUntilTheCommitAndReplaceById() throws IOException {
            try (SearchIndex index = new SearchIndex()) {
                index.put("a", "taza");
                assertThat(index.search("taza", 10)).isEmpty();
                index.commit();
                assertThat(index.search("taza", 10)).hasSize(1);
                index.put("a", "plato");
                index.commit();
                assertThat(index.search("taza", 10)).isEmpty();
                assertThat(index.search("plato", 10)).hasSize(1);
            }
        }
    }
}
