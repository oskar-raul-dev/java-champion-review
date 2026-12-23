package dev.raul.oskar.learning.java.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import dev.raul.oskar.learning.java.architecture.adapters.cli.CliAdapter;
import dev.raul.oskar.learning.java.architecture.adapters.http.HttpAdapter;
import dev.raul.oskar.learning.java.architecture.adapters.jdbc.JdbcOrders;
import dev.raul.oskar.learning.java.architecture.adapters.memory.InMemoryOrders;
import dev.raul.oskar.learning.java.architecture.application.PlaceOrder;
import dev.raul.oskar.learning.java.architecture.cqrs.EventSourcedCart;
import dev.raul.oskar.learning.java.architecture.cqrs.EventSourcedCart.ItemAdded;
import dev.raul.oskar.learning.java.architecture.cqrs.EventSourcedCart.ItemRemoved;
import dev.raul.oskar.learning.java.architecture.domain.Catalog;
import dev.raul.oskar.learning.java.architecture.domain.DomainEvent;
import dev.raul.oskar.learning.java.architecture.domain.Order;
import dev.raul.oskar.learning.java.architecture.domain.OrderId;
import dev.raul.oskar.learning.java.architecture.domain.OrderLine;
import dev.raul.oskar.learning.java.architecture.domain.OrderRepository;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ArchitectureTest {

    private static final Catalog CATALOG = InMemoryOrders.catalog(Map.of("CAF-0001", 12_000L, "TAZ-0001", 8_500L));

    @Nested
    class TheAggregate {

        @Test
        void itProtectsItsInvariants() {
            Order order = new Order(new OrderId(1), "ana");
            assertThatIllegalStateException().isThrownBy(order::place).withMessageContaining("al menos una línea");
            order.add(new OrderLine("CAF-0001", 2, 12_000));
            order.place();
            assertThatIllegalStateException().isThrownBy(() -> order.add(new OrderLine("TAZ-0001", 1, 8_500)));
            assertThatIllegalArgumentException().isThrownBy(() -> new OrderLine("CAF-0001", 0, 12_000));
        }

        @Test
        void placingAnOrderRaisesADomainEvent() {
            Order order = new Order(new OrderId(7), "ana");
            order.add(new OrderLine("CAF-0001", 2, 12_000));
            order.place();
            assertThat(order.pullEvents()).containsExactly(new DomainEvent.OrderPlaced(new OrderId(7), "ana", 24_000));
            assertThat(order.pullEvents()).isEmpty(); // se publican una vez
        }
    }

    /** La misma prueba de contrato para cada adaptador del puerto: el dominio no distingue memoria de JDBC. */
    @Nested
    class RepositoryContract {

        static Stream<Arguments> repositories() throws Exception {
            var connection = DriverManager.getConnection("jdbc:h2:mem:arch-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
            return Stream.of(Arguments.of("memoria", new InMemoryOrders()), Arguments.of("jdbc", new JdbcOrders(connection)));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("repositories")
        void theUseCaseWorksWithAnyRepository(String name, OrderRepository repository) {
            List<DomainEvent> published = new ArrayList<>();
            PlaceOrder placeOrder = new PlaceOrder(repository, CATALOG, published::add);
            Map<String, Integer> quantities = new LinkedHashMap<>();
            quantities.put("CAF-0001", 2);
            quantities.put("TAZ-0001", 1);
            long id = placeOrder.place("ana", quantities);

            Order saved = repository.byId(new OrderId(id)).orElseThrow();
            assertThat(saved.status()).isEqualTo(Order.Status.PLACED);
            assertThat(saved.totalCents()).isEqualTo(32_500);
            assertThat(saved.lines()).extracting(OrderLine::sku).containsExactly("CAF-0001", "TAZ-0001");
            assertThat(published).containsExactly(new DomainEvent.OrderPlaced(new OrderId(id), "ana", 32_500));
        }
    }

    @Nested
    class InboundAdapters {

        private PlaceOrder placeOrder() {
            return new PlaceOrder(new InMemoryOrders(), CATALOG, e -> { });
        }

        @Test
        void theHttpAdapterTranslatesRequestsAndDomainErrors() throws Exception {
            try (HttpAdapter http = new HttpAdapter(placeOrder())) {
                String base = "http://127.0.0.1:" + http.start() + "/pedidos";
                HttpClient client = HttpClient.newHttpClient();
                HttpResponse<String> created = client.send(HttpRequest.newBuilder(URI.create(base + "?cliente=ana&CAF-0001=2"))
                        .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
                assertThat(created.statusCode()).isEqualTo(201);
                assertThat(created.body()).isEqualTo("pedido 1");
                HttpResponse<String> invalid = client.send(HttpRequest.newBuilder(URI.create(base + "?cliente=ana&NADA-0001=1"))
                        .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
                assertThat(invalid.statusCode()).isEqualTo(422); // un error del dominio, no un 500
                assertThat(invalid.body()).contains("SKU desconocido");
            }
        }

        @Test
        void theCliAdapterUsesTheSameUseCase() {
            CliAdapter cli = new CliAdapter(placeOrder());
            assertThat(cli.run("ana", "CAF-0001=2")).isEqualTo("pedido 1 confirmado");
            assertThat(cli.run("ana")).startsWith("uso:");
        }
    }

    /** La regla de la arquitectura hexagonal, comprobada leyendo los imports (ArchUnit lo hace mejor: el ⚡). */
    @Nested
    class DependencyRules {

        private static final Path BASE = Path.of("src/main/java/dev/raul/oskar/learning/java/architecture");

        private static List<String> importsOf(String layer) throws IOException {
            try (Stream<Path> files = Files.walk(BASE.resolve(layer))) {
                return files.filter(p -> p.toString().endsWith(".java"))
                        .flatMap(p -> {
                            try {
                                return Files.readAllLines(p).stream();
                            } catch (IOException e) {
                                throw new java.io.UncheckedIOException(e);
                            }
                        })
                        .filter(line -> line.startsWith("import "))
                        .toList();
            }
        }

        @Test
        void theDomainDependsOnNothingButTheJdk() throws IOException {
            assertThat(importsOf("domain")).allMatch(i -> i.startsWith("import java.util") || i.startsWith("import java.lang"))
                    .noneMatch(i -> i.contains(".adapters.") || i.contains(".application.") || i.contains("java.sql"));
        }

        @Test
        void theApplicationKnowsTheDomainButNoAdapter() throws IOException {
            assertThat(importsOf("application")).noneMatch(i -> i.contains(".adapters."))
                    .noneMatch(i -> i.contains("java.sql") || i.contains("com.sun.net"));
        }
    }

    @Nested
    class EventSourcingAndCqrs {

        @Test
        void theStateIsRebuiltFromTheEvents() {
            var store = new EventSourcedCart.EventStore();
            store.append(new ItemAdded("c1", "CAF-0001", 2));
            store.append(new ItemAdded("c2", "CAF-0001", 5));
            store.append(new ItemAdded("c1", "TAZ-0001", 1));
            store.append(new ItemAdded("c1", "CAF-0001", 1));
            store.append(new ItemRemoved("c1", "TAZ-0001"));
            assertThat(EventSourcedCart.rebuild(store.stream("c1"))).containsExactly(Map.entry("CAF-0001", 3));
            assertThat(EventSourcedCart.rebuild(store.stream("c1").subList(0, 2))).hasSize(2); // el estado en el pasado
        }

        @Test
        void aProjectionAnswersQueriesWithoutTouchingTheWriteModel() {
            var store = new EventSourcedCart.EventStore();
            store.append(new ItemAdded("c1", "CAF-0001", 2));
            store.append(new ItemAdded("c2", "CAF-0001", 5));
            store.append(new ItemAdded("c2", "TAZ-0001", 1));
            store.append(new ItemRemoved("c2", "TAZ-0001"));
            assertThat(EventSourcedCart.unitsInCarts(store.all())).containsExactly(Map.entry("CAF-0001", 7));
        }
    }
}
