package dev.raul.oskar.learning.java.mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import dev.raul.oskar.learning.java.mockito.Checkout.Line;
import dev.raul.oskar.learning.java.mockito.Checkout.Notifier;
import dev.raul.oskar.learning.java.mockito.Checkout.Payments;
import dev.raul.oskar.learning.java.mockito.Checkout.Stock;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockMakers;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.exceptions.misusing.InvalidUseOfMatchersException;
import org.mockito.exceptions.misusing.MissingMethodInvocationException;
import org.mockito.exceptions.misusing.UnnecessaryStubbingException;
import org.mockito.exceptions.verification.NoInteractionsWanted;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

class MockitoTest {

    private static final List<Line> TWO_COFFEES = List.of(new Line("CAF-0001", 2, 10_000));

    /** Los cinco dobles de Meszaros escritos a mano: estado (fake, spy) frente a interacción (mock). */
    @Nested
    class HandWrittenDoubles {

        @Test
        void stubSpyAndFakeVerifyByState() {
            var stock = new Doubles.FakeStock().with("CAF-0001", 5);
            var notifier = new Doubles.SpyNotifier();
            var receipt = new Checkout(stock, new Doubles.StubPayments("CH-7"), notifier).place("ana", TWO_COFFEES);
            assertThat(receipt).isEqualTo(new Checkout.Receipt("CH-7", 23_200)); // 20,000 + 16 %
            assertThat(stock.available("CAF-0001")).isEqualTo(3);              // el fake guarda estado de verdad
            assertThat(notifier.sent).containsExactly("ana: Tu pedido CH-7 está confirmado");
        }

        @Test
        void aMockVerifiesItsOwnExpectationsAndADummyMustNotBeUsed() {
            var payments = new Doubles.MockPayments("ana", 23_200);
            new Checkout(new Doubles.FakeStock().with("CAF-0001", 5), payments, new Doubles.SpyNotifier()).place("ana", TWO_COFFEES);
            payments.verify();

            var noStock = new Checkout(new Doubles.FakeStock(), new Doubles.StubPayments("x"), new Doubles.DummyNotifier());
            assertThatIllegalStateException().isThrownBy(() -> noStock.place("ana", TWO_COFFEES)); // el dummy no se tocó
        }

        @Test
        void aJdkProxyIsTheFirstBrickOfAMockingLibrary() {
            List<Recorder.Call> calls = new ArrayList<>();
            Stock stock = Recorder.recording(Stock.class, calls);
            assertThat(stock.available("CAF-0001")).isZero(); // valor por defecto, como un mock de Mockito
            stock.reserve("CAF-0001", 2);
            assertThat(calls).containsExactly(new Recorder.Call("available", List.of("CAF-0001")),
                    new Recorder.Call("reserve", List.of("CAF-0001", 2)));
        }
    }

    /** Una cadena de llamadas, para los deep stubs (los genéricos borrados no sirven: el tipo de retorno se pierde). */
    interface Shop {
        LastOrder lastOrder();
    }

    interface LastOrder {
        String customer();
    }

    @Nested
    class TheApi {

        @Test
        void whenThenReturnAndVerify() {
            Stock stock = mock(Stock.class);
            Payments payments = mock(Payments.class);
            Notifier notifier = mock(Notifier.class);
            when(stock.available("CAF-0001")).thenReturn(5);
            when(payments.charge(anyString(), anyLong())).thenReturn("CH-9");

            new Checkout(stock, payments, notifier).place("ana", TWO_COFFEES);

            verify(payments).charge("ana", 23_200);
            verify(stock, times(1)).reserve("CAF-0001", 2);
            verify(notifier).send(eq("ana"), argThat(m -> m.contains("CH-9")));
            assertThat(mock(Stock.class).available("lo-que-sea")).isZero(); // sin stubbing: el valor por defecto
        }

        @Test
        void interactionsAreVerifiedInOrderAndNothingElseHappened() {
            Stock stock = mock(Stock.class);
            Payments payments = mock(Payments.class);
            Notifier notifier = mock(Notifier.class);
            when(stock.available(anyString())).thenReturn(10);
            when(payments.charge(anyString(), anyLong())).thenReturn("CH-1");

            new Checkout(stock, payments, notifier).place("ana", TWO_COFFEES);

            InOrder order = inOrder(stock, payments, notifier);
            order.verify(stock).available("CAF-0001");
            order.verify(payments).charge("ana", 23_200);   // se cobra antes de reservar…
            order.verify(stock).reserve("CAF-0001", 2);
            order.verify(notifier).send(eq("ana"), anyString()); // …y se avisa al final
            verifyNoMoreInteractions(payments);
        }

        @Test
        void withoutStockNothingIsChargedNorReserved() {
            Stock stock = mock(Stock.class);
            Payments payments = mock(Payments.class);
            Notifier notifier = mock(Notifier.class);
            when(stock.available("CAF-0001")).thenReturn(1);

            assertThatIllegalStateException().isThrownBy(() -> new Checkout(stock, payments, notifier).place("ana", TWO_COFFEES));
            verify(stock, never()).reserve(anyString(), anyInt());
            verifyNoInteractions(payments, notifier);
            assertThatThrownBy(() -> verifyNoMoreInteractions(stock)).isInstanceOf(NoInteractionsWanted.class)
                    .hasMessageContaining("Checkout.place"); // la consulta de stock no se verificó
        }

        @Test
        void thenAnswerComputesTheResponseFromTheArguments() {
            Payments payments = mock(Payments.class);
            when(payments.charge(anyString(), anyLong()))
                    .thenAnswer(inv -> inv.getArgument(0) + "-" + inv.<Long>getArgument(1));
            assertThat(payments.charge("ana", 500)).isEqualTo("ana-500");
        }

        @Test
        void consecutiveAnswersAndExceptions() {
            Payments payments = mock(Payments.class);
            when(payments.charge(anyString(), anyLong()))
                    .thenThrow(new IllegalStateException("pasarela caída"))
                    .thenReturn("CH-2");
            assertThatIllegalStateException().isThrownBy(() -> payments.charge("ana", 1));
            assertThat(payments.charge("ana", 1)).isEqualTo("CH-2");
            assertThat(payments.charge("ana", 1)).isEqualTo("CH-2"); // la última respuesta se repite
        }

        @Test
        void anArgumentCaptorGrabsWhatWasPassed() {
            Notifier notifier = mock(Notifier.class);
            notifier.send("ana", "hola");
            notifier.send("luis", "adiós");
            ArgumentCaptor<String> messages = ArgumentCaptor.forClass(String.class);
            verify(notifier, times(2)).send(anyString(), messages.capture());
            assertThat(messages.getAllValues()).containsExactly("hola", "adiós");
        }

        @Test
        void onASpyWhenCallsTheRealMethodSoUseDoReturn() {
            List<String> real = new ArrayList<>();
            List<String> spied = spy(real);
            assertThatThrownBy(() -> when(spied.get(0)).thenReturn("x")) // when(...) llama a get(0) de verdad
                    .isInstanceOf(IndexOutOfBoundsException.class);
            doReturn("x").when(spied).get(0);                           // doReturn no llama al método real
            assertThat(spied.get(0)).isEqualTo("x");
            spied.add("a");
            assertThat(spied).hasSize(1);                               // lo no stubeado sigue siendo real
        }

        @Test
        void bddMockitoIsTheSameApiWithGivenWhenThenNames() {
            Payments payments = mock(Payments.class);
            given(payments.charge("ana", 100)).willReturn("CH-3");
            assertThat(payments.charge("ana", 100)).isEqualTo("CH-3");
            then(payments).should().charge("ana", 100);
        }

        @Test
        void deepStubsReturnMocksFromMocks() {
            Shop shop = mock(Shop.class, RETURNS_DEEP_STUBS);
            when(shop.lastOrder().customer()).thenReturn("ana"); // un mock que devuelve un mock: mala señal de diseño
            assertThat(shop.lastOrder().customer()).isEqualTo("ana");
            assertThat(mockingDetails(shop.lastOrder()).isMock()).isTrue();
        }
    }

    /** {@code @Mock}, {@code @InjectMocks} y {@code @Captor} con la extensión, que además activa los strict stubs. */
    @Nested
    @ExtendWith(MockitoExtension.class)
    class Annotations {

        @Mock
        Stock stock;
        @Mock
        Payments payments;
        @Mock
        Notifier notifier;
        @InjectMocks
        Checkout checkout; // por constructor: esconde qué necesita la clase (una mala práctica frecuente)
        @Captor
        ArgumentCaptor<Long> cents;

        @Test
        void theExtensionCreatesAndInjectsTheMocks() {
            when(stock.available("CAF-0001")).thenReturn(2);
            when(payments.charge(eq("ana"), cents.capture())).thenReturn("CH-5");
            assertThat(checkout.place("ana", TWO_COFFEES).chargeId()).isEqualTo("CH-5");
            assertThat(cents.getValue()).isEqualTo(23_200L);
        }
    }

    @Nested
    class Misuse {

        @Test
        void matchersAndRawValuesCannotBeMixed() {
            Payments payments = mock(Payments.class);
            // charge(anyString(), 100) deja un solo matcher en la pila para dos argumentos
            assertThatThrownBy(() -> when(payments.charge(anyString(), 100)).thenReturn("x"))
                    .isInstanceOf(InvalidUseOfMatchersException.class)
                    .hasMessageContaining("2 matchers expected, 1 recorded");
            Mockito.reset(payments);
            when(payments.charge(anyString(), eq(100L))).thenReturn("x"); // todos con matchers
            assertThat(payments.charge("ana", 100)).isEqualTo("x");
        }

        @Test
        void whenNeedsACallOnAMockInFlight() throws InterruptedException {
            // when(x) lee "la última invocación sobre un mock" de un ThreadLocal. En un hilo nuevo no hubo ninguna
            // (en este, una prueba anterior pudo dejar una, como muestra equalsAndHashCodeAreNotStubbable)
            Throwable[] thrown = new Throwable[1];
            Thread fresh = Thread.ofPlatform().start(() -> {
                try {
                    when("no es un mock".length()).thenReturn(3);
                } catch (Throwable t) {
                    thrown[0] = t;
                }
            });
            fresh.join();
            assertThat(thrown[0]).isInstanceOf(MissingMethodInvocationException.class);
        }

        @Test
        void strictStubsFailOnUnusedStubbing() {
            MockitoSession session = Mockito.mockitoSession().strictness(Strictness.STRICT_STUBS).startMocking();
            Payments payments = mock(Payments.class);
            when(payments.charge("ana", 1)).thenReturn("nunca se usa");
            assertThatThrownBy(session::finishMocking).isInstanceOf(UnnecessaryStubbingException.class);
        }

        @Test
        void equalsAndHashCodeAreNotStubbable() {
            Stock stock = mock(Stock.class);
            Stock other = mock(Stock.class);
            assertThat(stock).isEqualTo(stock).isNotEqualTo(other); // identidad, siempre
            // hashCode() no se intercepta, así que when(...) toma la última invocación sobre un mock que quedó en el
            // ThreadLocal: ¡stubea other.available en silencio!
            other.available("x");
            when(stock.hashCode()).thenReturn(1);
            assertThat(other.available("x")).isEqualTo(1);
        }
    }

    /** Lo que Mockito 5 hace con el mock maker inline: clases final, estáticos y constructores. */
    @Nested
    class Inline {

        @Test
        void finalClassesAreMockedInPlaceByTheInlineMockMaker() {
            ReceiptPrinter printer = mock(ReceiptPrinter.class); // ReceiptPrinter es final
            printer.print("CH-1", 1);
            verify(printer).print("CH-1", 1);
            assertThat(printer.getClass()).isSameAs(ReceiptPrinter.class); // la misma clase, retransformada

            Stock subclass = mock(Stock.class, withSettings().mockMaker(MockMakers.SUBCLASS));
            assertThat(subclass.getClass().getName()).contains("MockitoMock");  // una clase generada por ByteBuddy
            assertThat(mockingDetails(subclass).getMockCreationSettings().getMockMaker()).isEqualTo(MockMakers.SUBCLASS);
        }

        @Test
        void mockedStaticReplacesAStaticMethodInsideTheBlock() {
            Stock stock = mock(Stock.class);
            Payments payments = mock(Payments.class);
            when(stock.available(anyString())).thenReturn(9);
            try (MockedStatic<TaxRules> tax = mockStatic(TaxRules.class)) {
                tax.when(() -> TaxRules.taxFor(anyLong())).thenReturn(0L);
                new Checkout(stock, payments, mock(Notifier.class)).place("ana", TWO_COFFEES);
                verify(payments).charge("ana", 20_000); // sin impuesto
                tax.verify(() -> TaxRules.taxFor(20_000));
            }
            assertThat(TaxRules.taxFor(100)).isEqualTo(16); // fuera del bloque, el real
        }

        @Test
        void mockedConstructionInterceptsNew() {
            Stock stock = mock(Stock.class);
            when(stock.available(anyString())).thenReturn(9);
            try (MockedConstruction<ReceiptPrinter> printers = mockConstruction(ReceiptPrinter.class)) {
                new Checkout(stock, mock(Payments.class), mock(Notifier.class)).place("ana", TWO_COFFEES);
                assertThat(printers.constructed()).hasSize(1);
                verify(printers.constructed().get(0)).print(null, 23_200); // el cargo de un mock sin stub: null
            }
        }

        @Test
        void selfAttachingWarnsOnJdk21UnlessMockitoIsAJavaagent() throws Exception {
            String classpath = System.getProperty("java.class.path");
            String mockitoJar = Arrays.stream(classpath.split(File.pathSeparator))
                    .filter(e -> e.contains("mockito-core")).findFirst().orElseThrow();
            String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

            String selfAttached = run(List.of(java, "-Xshare:off", "-cp", classpath, SelfAttach.class.getName()));
            assertThat(selfAttached).contains("mock listo")
                    .contains("Mockito is currently self-attaching")           // el aviso de Mockito
                    .contains("A Java agent has been loaded dynamically");      // el de la JVM (JEP 451)

            String asAgent = run(List.of(java, "-Xshare:off", "-javaagent:" + mockitoJar, "-cp", classpath,
                    SelfAttach.class.getName()));
            assertThat(asAgent).contains("mock listo").doesNotContain("loaded dynamically").doesNotContain("self-attaching");
        }

        private static String run(List<String> command) throws Exception {
            Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
            return out;
        }
    }
}
