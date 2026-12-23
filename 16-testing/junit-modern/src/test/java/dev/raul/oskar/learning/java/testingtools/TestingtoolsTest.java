package dev.raul.oskar.learning.java.testingtools;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.jqwik.api.Arbitraries;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

class TestingtoolsTest {

    /** Generadores de jqwik usados a mano: buscar un contraejemplo de la versión ingenua (las propiedades, aparte). */
    @Nested
    class Generators {

        @Test
        void aGeneratorFindsTheCounterexampleThatExamplesMissed() {
            long[] examples = Split.naive(1_000, 4); // el ejemplo "obvio" pasa: 250 × 4
            assertThat(Arrays.stream(examples).sum()).isEqualTo(1_000);

            var counterexample = Arbitraries.longs().between(1, 10_000).tuple2()
                    .flatMap(t -> Arbitraries.integers().between(2, 9).map(p -> new long[] {t.get1(), p}))
                    .sampleStream().limit(1_000)
                    .filter(c -> Arrays.stream(Split.naive(c[0], (int) c[1])).sum() != c[0])
                    .findFirst();
            assertThat(counterexample).isPresent(); // con 1,000 muestras aparece siempre (p. ej., 1000 / 3)
        }

        @Test
        void invalidInputIsRejected() {
            assertThatIllegalArgumentException().isThrownBy(() -> Split.evenly(100, 0));
        }
    }

    /** WireMock: un servidor HTTP de verdad, programado por la prueba. */
    @Nested
    class Http {

        private WireMockServer server;
        private ExchangeRates rates;

        @BeforeEach
        void start() {
            server = new WireMockServer(options().dynamicPort());
            server.start();
            rates = new ExchangeRates(URI.create(server.baseUrl()), Duration.ofMillis(300), 3);
        }

        @AfterEach
        void stop() {
            server.stop();
        }

        @Test
        void aNormalResponseIsParsed() throws Exception {
            server.stubFor(get("/rates/USD/MXN").willReturn(aResponse().withBody("rate=17.25")));
            assertThat(rates.rate("USD", "MXN")).isEqualByComparingTo(new BigDecimal("17.25"));
            server.verify(1, getRequestedFor(urlEqualTo("/rates/USD/MXN")));
        }

        @Test
        void aServerErrorIsRetried() throws Exception {
            server.stubFor(get("/rates/USD/MXN").inScenario("falla").whenScenarioStateIs(Scenario.STARTED)
                    .willReturn(aResponse().withStatus(503)).willSetStateTo("recuperado"));
            server.stubFor(get("/rates/USD/MXN").inScenario("falla").whenScenarioStateIs("recuperado")
                    .willReturn(aResponse().withBody("rate=17.30")));
            assertThat(rates.rate("USD", "MXN")).isEqualByComparingTo("17.30");
            server.verify(2, getRequestedFor(urlEqualTo("/rates/USD/MXN")));
        }

        @Test
        void aSlowServerTimesOutOnEveryAttempt() {
            server.stubFor(get("/rates/USD/MXN").willReturn(aResponse().withBody("rate=1").withFixedDelay(1_000)));
            assertThatThrownBy(() -> rates.rate("USD", "MXN")).isInstanceOf(HttpTimeoutException.class);
            server.verify(3, getRequestedFor(urlEqualTo("/rates/USD/MXN")));
        }

        @Test
        void aClientErrorIsNotRetriedAndGarbageIsRejected() {
            server.stubFor(get("/rates/XXX/MXN").willReturn(aResponse().withStatus(404)));
            server.stubFor(get("/rates/EUR/MXN").willReturn(aResponse().withBody("<html>mantenimiento</html>")));
            assertThatIllegalArgumentException().isThrownBy(() -> rates.rate("XXX", "MXN"));
            server.verify(1, getRequestedFor(urlEqualTo("/rates/XXX/MXN")));
            assertThatThrownBy(() -> rates.rate("EUR", "MXN")).isInstanceOf(IOException.class).hasMessageContaining("inesperada");
        }
    }

    /** La misma clase JDBC contra H2 y contra el PostgreSQL de verdad en un contenedor. */
    @Nested
    @Testcontainers(disabledWithoutDocker = true)
    class Database {

        @Container
        static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

        @Test
        void theUpsertWorksOnRealPostgres() throws SQLException {
            try (Connection c = DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())) {
                StockTable stock = new StockTable(c);
                stock.add("CAF-0001", 5);
                stock.add("CAF-0001", 3);
                assertThat(stock.quantity("CAF-0001")).isEqualTo(8);
            }
        }

        @Test
        void h2DoesNotSpeakThePostgresDialect() throws SQLException {
            try (Connection c = DriverManager.getConnection("jdbc:h2:mem:tt-" + UUID.randomUUID())) {
                StockTable stock = new StockTable(c);
                assertThatThrownBy(() -> stock.add("CAF-0001", 5)).isInstanceOf(SQLException.class)
                        .hasMessageContaining("Syntax error"); // la misma sentencia que en PostgreSQL funciona
            }
        }
    }

    /** Awaitility: esperar una condición en lugar de dormir un tiempo fijo. */
    @Nested
    class Async {

        @Test
        void awaitPollsUntilTheConditionHolds() {
            try (Mailer mailer = new Mailer(150)) {
                mailer.send("ana@example.com", "Pedido confirmado");
                assertThat(mailer.sent()).isEmpty(); // todavía no salió
                await().atMost(Duration.ofSeconds(5)).pollInterval(Duration.ofMillis(20))
                        .until(() -> mailer.sent().size() == 1);
                assertThat(mailer.sent()).containsExactly("ana@example.com: Pedido confirmado");
            }
        }

        @Test
        void awaitFailsWithAClearMessageWhenTheDeadlinePasses() {
            try (Mailer mailer = new Mailer(5_000)) {
                mailer.send("ana@example.com", "lento");
                assertThatThrownBy(() -> await().atMost(Duration.ofMillis(200)).until(() -> !mailer.sent().isEmpty()))
                        .isInstanceOf(org.awaitility.core.ConditionTimeoutException.class)
                        .hasMessageContaining("200 milliseconds");
            }
        }
    }

    /** ArchUnit: reglas de dependencias sobre el bytecode compilado (la versión seria de la prueba de imports). */
    @Nested
    class Architecture {

        private final JavaClasses lesson = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("dev.raul.oskar.learning.java.testingtools");

        @Test
        void onlyTheTableClassesTouchJdbc() {
            noClasses().that().haveSimpleNameNotEndingWith("Table")
                    .should().dependOnClassesThat().resideInAPackage("java.sql..")
                    .check(lesson);
        }

        @Test
        void aViolatedRuleReportsWhoBrokeIt() {
            var result = classes().that().haveSimpleName("ExchangeRates")
                    .should().onlyDependOnClassesThat().resideInAnyPackage("java.lang..", "java.math..")
                    .evaluate(lesson);
            assertThat(result.hasViolation()).isTrue();
            assertThat(result.getFailureReport().getDetails()).anyMatch(d -> d.contains("java.net.http.HttpClient"));
        }
    }

    /** AssertJ más allá de assertThat: soft assertions y comparación recursiva. */
    @Nested
    class AssertJ {

        record Line(String sku, int quantity) {
        }

        record Order(String customer, List<Line> lines) {
        }

        @Test
        void softAssertionsReportEveryFailureAtOnce() {
            Order order = new Order("ana", List.of(new Line("CAF-0001", 2)));
            assertThatThrownBy(() -> SoftAssertions.assertSoftly(soft -> {
                soft.assertThat(order.customer()).isEqualTo("luis");
                soft.assertThat(order.lines()).hasSize(3);
                soft.assertThat(order.lines().get(0).sku()).isEqualTo("CAF-0001");
            })).isInstanceOf(AssertionError.class).hasMessageContaining("Multiple Failures (2 failures)");
        }

        @Test
        void recursiveComparisonComparesFieldByFieldAndCanIgnoreSome() {
            Order expected = new Order("ana", List.of(new Line("CAF-0001", 2)));
            Order actual = new Order("ANA", List.of(new Line("CAF-0001", 2)));
            assertThat(actual).usingRecursiveComparison().ignoringFields("customer").isEqualTo(expected);
            assertThat(actual).extracting(Order::lines).asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.LIST)
                    .singleElement().hasFieldOrPropertyWithValue("quantity", 2);
        }
    }
}
