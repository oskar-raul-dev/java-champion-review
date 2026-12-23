package dev.raul.oskar.learning.java.reflection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ReflectionTest {

    @Nested
    class Basics {

        @Test
        void fourWaysGiveTheSameClassObject() throws Exception {
            assertThat(Inspector.fourWays(new Product("CAF-0001", 1))).hasSize(4).containsOnly(Product.class);
        }

        @Test
        void membersAndModifiers() {
            assertThat(Inspector.fields(Product.class)).containsExactly(
                    "public static final String CURRENCY", "private static int created",
                    "private final String sku", "private long priceCents");
            assertThat(Inspector.publicMethods(Product.class)).containsExactly("created", "discount", "priceCents", "sku");
        }

        @Test
        void privateMembersOfYourOwnCodeAreReachable() throws Exception {
            Constructor<Product> hidden = Product.class.getDeclaredConstructor(String.class);
            hidden.setAccessible(true); // mismo módulo (el sin nombre): permitido
            Product p = hidden.newInstance("TAZ-0001");
            Field price = Product.class.getDeclaredField("priceCents");
            price.setAccessible(true);
            price.setLong(p, 8_500);
            assertThat(p.priceCents()).isEqualTo(8_500);

            Field sku = Product.class.getDeclaredField("sku");
            sku.setAccessible(true);
            sku.set(p, "OTRO-0001"); // ¡un campo final de una clase normal se puede cambiar!
            assertThat(p.sku()).isEqualTo("OTRO-0001");
        }

        @Test
        void exceptionsInsideAReflectiveCallComeWrapped() throws Exception {
            Method discount = Product.class.getMethod("discount", int.class);
            Product p = new Product("CAF-0001", 10_000);
            discount.invoke(p, 10);
            assertThat(p.priceCents()).isEqualTo(9_000);
            Method parse = Integer.class.getMethod("parseInt", String.class);
            assertThatThrownBy(() -> parse.invoke(null, "x"))
                    .isInstanceOf(InvocationTargetException.class)
                    .cause().isInstanceOf(NumberFormatException.class);
        }
    }

    /** El encapsulamiento fuerte [16][17]: los internos del JDK no se abren con setAccessible. */
    @Nested
    class StrongEncapsulation {

        @Test
        void theJdkInternalsAreClosed() throws Exception {
            Field value = String.class.getDeclaredField("value");
            assertThatThrownBy(() -> value.setAccessible(true))
                    .isInstanceOf(InaccessibleObjectException.class)
                    .hasMessageContaining("module java.base does not \"opens java.lang\" to unnamed module");
            assertThat(value.trySetAccessible()).isFalse(); // la versión que no lanza
        }

        @Test
        void recordFieldsAreTrulyFinal() throws Exception {
            record Money(long cents) {
            }
            Field cents = Money.class.getDeclaredField("cents");
            cents.setAccessible(true);
            Money m = new Money(100);
            assertThatThrownBy(() -> cents.setLong(m, 1)).isInstanceOf(IllegalAccessException.class); // a diferencia de Product.sku
        }
    }

    @Nested
    class GenericsAtRuntime {

        @Test
        void declarationsKeepTheirTypeArguments() throws Exception {
            var stock = (ParameterizedType) Generics.Catalog.class.getField("stockBySku").getGenericType();
            assertThat(stock.getRawType()).isEqualTo(Map.class);
            assertThat(stock.getActualTypeArguments()[0]).isEqualTo(String.class);
            assertThat(stock.getActualTypeArguments()[1].getTypeName()).isEqualTo("java.util.List<java.lang.Integer>");

            var prices = (ParameterizedType) Generics.Catalog.class.getField("prices").getGenericType();
            var wildcard = (WildcardType) prices.getActualTypeArguments()[0];
            assertThat(wildcard.getUpperBounds()).containsExactly(Number.class);

            TypeVariable<?> t = Generics.Catalog.class.getTypeParameters()[0];
            assertThat(t.getName()).isEqualTo("T");
            assertThat(t.getBounds()[0].getTypeName()).isEqualTo("java.lang.Comparable<T>");
            assertThat(Generics.Catalog.class.getField("best").getGenericType()).isEqualTo(t);
        }

        @Test
        void objectsLoseThemButASuperTypeTokenKeepsThem() {
            assertThat(new java.util.ArrayList<String>().getClass()).isEqualTo(new java.util.ArrayList<Integer>().getClass());
            var token = new Generics.TypeRef<List<Map<String, Long>>>() { };
            assertThat(token.type().getTypeName()).isEqualTo("java.util.List<java.util.Map<java.lang.String, java.lang.Long>>");
        }
    }

    @Nested
    class RecordsAndSealed {

        sealed interface Payment permits Card, Cash {
        }

        record Card(String last4, long cents) implements Payment {
        }

        record Cash(long cents) implements Payment {
        }

        @Test
        void recordComponentsAndTheCanonicalConstructor() throws Exception {
            RecordComponent[] components = Card.class.getRecordComponents();
            assertThat(Arrays.stream(components).map(RecordComponent::getName)).containsExactly("last4", "cents");
            Class<?>[] types = Arrays.stream(components).map(RecordComponent::getType).toArray(Class<?>[]::new);
            Card card = Card.class.getDeclaredConstructor(types).newInstance("4242", 500L);
            assertThat(components[0].getAccessor().invoke(card)).isEqualTo("4242");
        }

        @Test
        void sealedTypesListTheirPermittedSubclasses() {
            assertThat(Payment.class.isSealed()).isTrue();
            assertThat(Payment.class.getPermittedSubclasses()).containsExactly(Card.class, Cash.class);
        }
    }

    @Nested
    class MethodHandlesAndReflection {

        @Test
        void methodAndVarHandles() throws Throwable {
            Product p = new Product("CAF-0001", 10_000);
            Handles.discount(p, 20);
            assertThat(p.priceCents()).isEqualTo(8_000);
            Handles.PRICE.set(p, 5_000L); // el campo privado, con los permisos revisados una sola vez
            assertThat((long) Handles.PRICE.get(p)).isEqualTo(5_000L);
        }

        @Test
        void reflectionRunsOnMethodHandlesSinceJava18() throws Exception {
            Method thrower = ReflectionTest.class.getDeclaredMethod("boom");
            try {
                thrower.invoke(null);
            } catch (InvocationTargetException e) {
                // JEP 416: Method.invoke delega en un DirectMethodHandleAccessor (antes, en accesores generados)
                assertThat(Arrays.stream(e.getCause().getStackTrace()).map(StackTraceElement::getClassName))
                        .anyMatch(c -> c.contains("DirectMethodHandleAccessor"));
            }
        }
    }

    static void boom() {
        throw new IllegalStateException("desde una llamada reflexiva");
    }

    /** Proxies dinámicos y cómo funciona {@code @Transactional} de Spring. */
    @Nested
    class Proxies {

        @Test
        void aTransactionCommitsWhenTheMethodReturns() {
            var log = new Transactions.Log();
            Orders target = new Orders();
            OrderApi orders = Transactions.proxy(OrderApi.class, target, log);
            orders.place("CAF-0001");
            assertThat(log.events).containsExactly("begin place", "commit place");
            assertThat(Proxy.isProxyClass(orders.getClass())).isTrue();
            assertThat(orders).isNotInstanceOf(Orders.class); // un proxy JDK implementa la interfaz, no extiende la clase
        }

        @Test
        void uncheckedExceptionsRollBackCheckedOnesCommit() {
            var log = new Transactions.Log();
            OrderApi orders = Transactions.proxy(OrderApi.class, new Orders(), log);
            assertThatIllegalArgumentException().isThrownBy(() -> orders.place(" "));
            assertThatThrownBy(() -> orders.importFile("pedidos.csv")).isInstanceOf(IOException.class);
            assertThatThrownBy(() -> orders.importStrict("pedidos.csv")).isInstanceOf(IOException.class);
            assertThat(log.events).containsExactly(
                    "begin place", "rollback place",
                    "begin importFile", "commit importFile",       // ¡IOException hace commit por defecto!
                    "begin importStrict", "rollback importStrict"); // salvo con rollbackFor
        }

        @Test
        void selfInvocationSkipsTheProxy() {
            var log = new Transactions.Log();
            OrderApi orders = Transactions.proxy(OrderApi.class, new Orders(), log);
            orders.placeAll(List.of("CAF-0001", "TAZ-0001"));
            assertThat(log.events).containsExactly("begin placeAll", "commit placeAll"); // ningún "begin place"
        }

        @Test
        void jdkProxiesOnlyImplementInterfaces() {
            assertThatIllegalArgumentException().isThrownBy(() ->
                    Proxy.newProxyInstance(Product.class.getClassLoader(), new Class<?>[] {Product.class}, (p, m, a) -> null))
                    .withMessageContaining("is not an interface");
        }

        @Test
        void aSingletonThatDependsOnAPrototypeNeedsAProvider() {
            final class Cart {
            }
            final class Checkout {
                final Cart cart;
                final Supplier<Cart> carts;

                Checkout(Cart cart, Supplier<Cart> carts) {
                    this.cart = cart;
                    this.carts = carts;
                }
            }
            Supplier<Cart> prototype = Cart::new;
            Checkout singleton = new Checkout(prototype.get(), prototype); // se inyecta una vez, al crear el singleton
            assertThat(singleton.cart).isSameAs(singleton.cart);           // siempre el mismo "prototype"
            assertThat(singleton.carts.get()).isNotSameAs(singleton.carts.get()); // con un proveedor, uno nuevo cada vez
        }
    }
}
