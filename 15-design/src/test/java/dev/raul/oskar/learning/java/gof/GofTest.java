package dev.raul.oskar.learning.java.gof;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.gof.Behavioral.OrderCheck;
import dev.raul.oskar.learning.java.gof.Behavioral.OrderState;
import dev.raul.oskar.learning.java.gof.Structural.Bundle;
import dev.raul.oskar.learning.java.gof.Structural.Product;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.SubmissionPublisher;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Flow;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GofTest {

    private static final Behavioral.Order SMALL = new Behavioral.Order("ORD-1", "MX", 45_000, 3);
    private static final Behavioral.Order BIG = new Behavioral.Order("ORD-2", "US", 80_000, 1);

    @Nested
    class Creational_ {

        @Test
        void anEnumSingletonSharesStateAcrossEveryCaller() {
            String first = Creational.OrderIds.INSTANCE.next();
            String second = Creational.ORDER_IDS.next(); // la misma instancia
            assertThat(second).isGreaterThan(first);
            // el estado global: el resultado depende de cuántas pruebas lo usaron antes; por eso no se compara con "ORD-00000001"
        }

        @Test
        void anInjectedGeneratorIsDeterministic() {
            var ids = new Creational.OrderIdGenerator(1);
            assertThat(ids.next()).isEqualTo("ORD-00000001"); // cada prueba crea el suyo
            assertThat(ids.next()).isEqualTo("ORD-00000002");
        }

        @Test
        void aStaticFactoryChoosesTheSubtypeAndCanReuseInstances() {
            assertThat(Creational.PaymentMethod.parse("CARD:4242")).isEqualTo(new Creational.Card("4242"));
            assertThat(Creational.PaymentMethod.parse("CLABE:012180001234567891")).isInstanceOf(Creational.Transfer.class);
            assertThat(Creational.PaymentMethod.parse("CASH")).isSameAs(Creational.PaymentMethod.parse("CASH"));
            assertThatIllegalArgumentException().isThrownBy(() -> Creational.PaymentMethod.parse("BITCOIN"));
        }

        @Test
        void theBuilderValidatesRulesBetweenFieldsAtBuildTime() {
            var order = Creational.Order.builder("ana").sku("CAF-0001").coupon("NAVIDAD").build();
            assertThat(order.coupon()).isEqualTo("NAVIDAD");
            assertThat(order.gift()).isFalse();
            assertThatIllegalStateException().isThrownBy(() -> Creational.Order.builder("ana").build());
            assertThatIllegalStateException()
                    .isThrownBy(() -> Creational.Order.builder("ana").sku("CAF-0001").gift(true).build());
            assertThatThrownBy(() -> order.skus().add("X")).isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class Structural_ {

        @Test
        void theAdapterTranslatesCentsToTheBanksPesos() {
            Structural.PaymentGateway gateway = new Structural.BankGatewayAdapter(new Structural.LegacyBankClient());
            assertThat(gateway.charge("ORD-1", 12_550)).isTrue();
            assertThat(gateway.charge("ORD-2", 20_000_000)).isFalse(); // 200,000 pesos: el banco lo rechaza
        }

        @Test
        void decoratorsComposeInOrder() {
            var discountThenTax = Structural.base().then(Structural.discount(10)).then(Structural.tax(16));
            var taxThenDiscount = Structural.base().then(Structural.tax(16)).then(Structural.discount(10));
            assertThat(discountThenTax.cents(100_000)).isEqualTo(104_400);
            assertThat(taxThenDiscount.cents(100_000)).isEqualTo(104_400); // aquí conmutan...
            assertThat(Structural.base().then(Structural.discount(10)).then(Structural.discount(10)).cents(100_000))
                    .isEqualTo(81_000); // ...pero dos descuentos del 10 % no son uno del 20 %
        }

        @Test
        void theCachingProxyCallsTheRealCatalogOncePerSku() {
            var remote = new Structural.RemoteCatalog();
            Structural.Catalog catalog = new Structural.CachingCatalog(remote);
            long first = catalog.priceOf("CAF-0001");
            for (int i = 0; i < 100; i++) {
                assertThat(catalog.priceOf("CAF-0001")).isEqualTo(first);
            }
            catalog.priceOf("TAZ-0001");
            assertThat(remote.calls()).isEqualTo(2);
        }

        @Test
        void aCompositeTreatsBundlesAndProductsAlike() {
            var mugs = new Bundle("tazas", List.of(new Product("TAZ-0001", 8_500), new Product("TAZ-0002", 8_500)), 10);
            var breakfast = new Bundle("desayuno", List.of(new Product("CAF-0001", 12_000), mugs), 5);
            assertThat(mugs.priceCents()).isEqualTo(15_300);
            assertThat(breakfast.priceCents()).isEqualTo(25_935);
            assertThat(Behavioral.countProducts(breakfast)).isEqualTo(3);
        }
    }

    @Nested
    class Behavioral_ {

        @Test
        void strategiesAreJustFunctions() {
            assertThat(Behavioral.total(SMALL, Behavioral.FLAT)).isEqualTo(54_900);
            assertThat(Behavioral.total(SMALL, Behavioral.PER_ITEM)).isEqualTo(52_500);
            assertThat(Behavioral.total(BIG, Behavioral.FREE_OVER_500)).isEqualTo(80_000);
            assertThat(Behavioral.total(BIG, o -> o.country().equals("US") ? 30_000 : 0)).isEqualTo(110_000); // una nueva, en línea
        }

        @Test
        void observersCanUnsubscribeWithTheHandleTheyGot() {
            var events = new Behavioral.OrderEvents();
            List<String> mail = new ArrayList<>();
            List<String> audit = new ArrayList<>();
            Runnable stopMail = events.subscribe(mail::add);
            events.subscribe(audit::add);
            events.publish("OrderPlaced ORD-1");
            stopMail.run();
            events.publish("OrderPaid ORD-1");
            assertThat(mail).containsExactly("OrderPlaced ORD-1");
            assertThat(audit).containsExactly("OrderPlaced ORD-1", "OrderPaid ORD-1");
            assertThat(events.listenerCount()).isEqualTo(1);
        }

        @Test
        void theTemplateFixesTheSkeletonAndSubclassesFillTheSteps() {
            String csv = new Behavioral.CsvReport().render(List.of(SMALL, BIG));
            assertThat(csv).isEqualTo("id,pais,subtotal\nORD-1,MX,45000\nORD-2,US,80000\n");
            assertThat(Behavioral.renderWith(List.of(SMALL, BIG), "id,pais,subtotal\n",
                    o -> o.id() + "," + o.country() + "," + o.subtotalCents() + "\n")).isEqualTo(csv);
        }

        @Test
        void commandsCanBeUndone() {
            var cart = new Behavioral.Cart();
            cart.run(new Behavioral.AddItem("CAF-0001"));
            cart.run(new Behavioral.AddItem("TAZ-0001"));
            cart.run(new Behavioral.AddItem("CAF-0001"));
            cart.undo();
            assertThat(cart.items()).containsExactly("CAF-0001", "TAZ-0001");
            cart.undo();
            cart.undo();
            cart.undo(); // deshacer de más no falla
            assertThat(cart.items()).isEmpty();
        }

        @Test
        void theStateMachineRejectsInvalidTransitions() {
            assertThat(OrderState.PLACED.pay().ship().deliver()).isEqualTo(OrderState.DELIVERED);
            assertThat(OrderState.PAID.cancel()).isEqualTo(OrderState.CANCELLED);
            assertThatIllegalStateException().isThrownBy(() -> OrderState.SHIPPED.cancel())
                    .withMessage("no se puede cancelar un pedido SHIPPED");
            assertThatIllegalStateException().isThrownBy(() -> OrderState.PLACED.ship());
        }

        @Test
        void theChainStopsAtTheFirstFailure() {
            List<String> ran = new ArrayList<>();
            OrderCheck hasItems = o -> {
                ran.add("items");
                return o.items() > 0 ? Optional.empty() : Optional.of("sin productos");
            };
            OrderCheck shipsToMexico = o -> {
                ran.add("país");
                return o.country().equals("MX") ? Optional.empty() : Optional.of("solo enviamos a MX");
            };
            OrderCheck underLimit = o -> {
                ran.add("límite");
                return o.subtotalCents() <= 100_000 ? Optional.empty() : Optional.of("pasa el límite");
            };
            List<OrderCheck> chain = List.of(hasItems, shipsToMexico, underLimit);
            assertThat(Behavioral.firstFailure(SMALL, chain)).isEmpty();
            ran.clear();
            assertThat(Behavioral.firstFailure(BIG, chain)).contains("solo enviamos a MX");
            assertThat(ran).containsExactly("items", "país"); // el tercero no corrió
        }

        @Test
        void aSealedSwitchReplacesTheVisitor() {
            var bundle = new Bundle("pack", List.of(new Product("A", 100), new Product("B", 200)), 0);
            String viaVisitor = Behavioral.accept(bundle, new Behavioral.ItemVisitor<String>() {
                @Override
                public String visitProduct(Product product) {
                    return product.sku();
                }

                @Override
                public String visitBundle(Bundle b) {
                    return b.name() + b.items().stream().map(i -> Behavioral.accept(i, this)).toList();
                }
            });
            assertThat(viaVisitor).isEqualTo("pack[A, B]");
            assertThat(Behavioral.countProducts(bundle)).isEqualTo(2); // la misma idea, sin interfaz visitante
        }
    }

    /** Dónde vive cada patrón en el JDK: reconocerlos es media respuesta de entrevista. */
    @Nested
    class InTheJdk {

        @Test
        void flyweightAndFactoryMethod() {
            assertThat(Integer.valueOf(127)).isSameAs(Integer.valueOf(127));   // Flyweight: caché de -128 a 127
            assertThat(Integer.valueOf(128)).isNotSameAs(Integer.valueOf(128));
            assertThat(List.of()).isSameAs(List.of());                          // la fábrica reusa la lista vacía
            assertThat(Runtime.getRuntime()).isSameAs(Runtime.getRuntime());    // Singleton
        }

        @Test
        void adapterDecoratorAndProxy() throws IOException {
            String[] array = {"b", "a"};
            List<String> view = Arrays.asList(array); // Adapter: un arreglo visto como List
            view.set(0, "z");
            assertThat(array[0]).isEqualTo("z");     // escribe en el arreglo de abajo

            var in = new ByteArrayInputStream("café\n".getBytes(StandardCharsets.UTF_8));
            try (var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                assertThat(reader.readLine()).isEqualTo("café"); // Adapter (bytes → chars) + Decorator (búfer)
            }

            List<String> readOnly = Collections.unmodifiableList(new ArrayList<>(List.of("a")));
            assertThatThrownBy(() -> readOnly.add("b")).isInstanceOf(UnsupportedOperationException.class); // Proxy de protección

            @SuppressWarnings("unchecked") // Proxy devuelve Object: el tipo genérico se pierde (borrado de tipos)
            Comparable<String> proxy = (Comparable<String>) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] {Comparable.class}, (p, method, args) -> 42); // Proxy dinámico
            assertThat(proxy.compareTo("x")).isEqualTo(42);
        }

        @Test
        void strategyAndTemplateMethod() {
            List<String> skus = new ArrayList<>(List.of("TAZ-0001", "CAF-0001", "CAF-0002"));
            skus.sort(Comparator.reverseOrder()); // Strategy
            assertThat(skus).containsExactly("TAZ-0001", "CAF-0002", "CAF-0001");

            List<Integer> squares = new AbstractList<>() { // Template Method: get y size; el resto lo da la base
                @Override
                public Integer get(int index) {
                    return index * index;
                }

                @Override
                public int size() {
                    return 5;
                }
            };
            assertThat(squares).contains(16).containsSubsequence(0, 1, 4).hasSize(5);
            assertThat(squares.indexOf(9)).isEqualTo(3);
        }

        @Test
        void observerWithTheFlowApi() throws InterruptedException {
            List<String> received = Collections.synchronizedList(new ArrayList<>());
            CountDownLatch done = new CountDownLatch(1);
            try (var publisher = new SubmissionPublisher<String>()) { // Observer con contrapresión [9]
                publisher.subscribe(new Flow.Subscriber<>() {
                    private Flow.Subscription subscription;

                    @Override
                    public void onSubscribe(Flow.Subscription s) {
                        subscription = s;
                        s.request(1);
                    }

                    @Override
                    public void onNext(String item) {
                        received.add(item);
                        subscription.request(1); // pide de a uno: contrapresión
                    }

                    @Override
                    public void onError(Throwable t) {
                        done.countDown();
                    }

                    @Override
                    public void onComplete() {
                        done.countDown();
                    }
                });
                publisher.submit("OrderPlaced");
                publisher.submit("OrderPaid");
            }
            assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(received).containsExactly("OrderPlaced", "OrderPaid");
        }
    }
}
