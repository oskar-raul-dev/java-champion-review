package dev.raul.oskar.learning.java.solid;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.solid.OrderPlacement.OrderRequest;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Stack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SolidTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);
    private static final LocalDate TUESDAY = LocalDate.of(2026, 12, 22);
    private static final ZoneId CDMX = ZoneId.of("America/Mexico_City");

    private static Clock clockAt(LocalDate day) {
        return Clock.fixed(day.atTime(12, 0).atZone(CDMX).toInstant(), CDMX);
    }

    /** El seam en acción: una subclase que fija la fecha y calla el log, sin tocar la lógica del legado. */
    static final class LegacyAt extends LegacyOrderService {
        private final LocalDate day;
        final List<String> logged = new ArrayList<>();

        LegacyAt(LocalDate day) {
            this.day = day;
        }

        @Override
        protected LocalDate today() {
            return day;
        }

        @Override
        protected void log(String line) {
            logged.add(line);
        }
    }

    /**
     * Pruebas de caracterización (Feathers): fijan lo que el legado <em>hace hoy</em>, no lo que debería hacer. Se
     * escriben antes de refactorizar; si alguna cambia durante el refactor, el refactor cambió el comportamiento.
     */
    @Nested
    class Characterization {

        @AfterEach
        void resetGlobalState() {
            LegacyOrderService.reset(); // el estado estático obliga a esto: otro síntoma
        }

        @ParameterizedTest(name = "{0} {1}×{2} el {3} → {4}")
        @CsvSource({
                "REGULAR,  30000, 2, MONDAY,  60000",   // sin descuento, sin envío
                "REGULAR,  10000, 1, MONDAY,  19900",   // menos de 500 pesos: más 99 de envío
                "VIP,      30000, 2, MONDAY,  54000",   // 10 %
                "EMPLOYEE, 30000, 2, MONDAY,  51900",   // 30 %: 420 pesos, más envío
                "REGULAR,  30000, 2, TUESDAY, 57000",   // martes: 5 %
                "EMPLOYEE, 30000, 2, TUESDAY, 49800",   // el error, fijado tal cual: 30 % y además 5 %, más envío
        })
        void theLegacyTotalsAsTheyAreToday(String type, long unitCents, int quantity, String day, long expected) {
            LegacyAt legacy = new LegacyAt(day.equals("MONDAY") ? MONDAY : TUESDAY);
            String id = legacy.place(type, "ana@example.com", unitCents, quantity);
            assertThat(LegacyOrderService.ORDERS).containsEntry(id, expected);
            assertThat(LegacyOrderService.SENT_MAILS).containsExactly(
                    "ana@example.com: tu pedido " + id + " por " + expected + " centavos");
        }

        @Test
        void theLegacyRejectsWhatTheRefactorMustAlsoReject() {
            LegacyAt legacy = new LegacyAt(MONDAY);
            assertThatIllegalArgumentException().isThrownBy(() -> legacy.place("REGULAR", "ana@example.com", 100, 0));
            assertThatIllegalArgumentException().isThrownBy(() -> legacy.place("REGULAR", "sin-arroba", 100, 1));
            assertThatIllegalArgumentException().isThrownBy(() -> legacy.place("GOLD", "ana@example.com", 100, 1));
            assertThat(LegacyOrderService.ORDERS).isEmpty();
        }

        @ParameterizedTest(name = "{0} el {1}")
        @CsvSource({"REGULAR, MONDAY", "VIP, MONDAY", "EMPLOYEE, MONDAY", "REGULAR, TUESDAY", "VIP, TUESDAY"})
        void theRefactorMatchesTheLegacyOutsideTheKnownBug(String type, String day) {
            LocalDate date = day.equals("MONDAY") ? MONDAY : TUESDAY;
            new LegacyAt(date).place(type, "ana@example.com", 30_000, 2);
            var orders = new ShopWiring.InMemoryOrders();
            var notifier = new ShopWiring.RecordingNotifier();
            new OrderPlacement(orders, notifier, clockAt(date))
                    .place(new OrderRequest(Pricing.of(type), "ana@example.com", 30_000, 2));
            assertThat(orders.totals()).isEqualTo(LegacyOrderService.ORDERS);
            assertThat(notifier.sent()).isEqualTo(LegacyOrderService.SENT_MAILS);
        }
    }

    @Nested
    class SingleResponsibilityAndDependencyInversion {

        @Test
        void theRefactoredServiceIsTestedWithFakesAndAFixedClock() {
            var orders = new ShopWiring.InMemoryOrders();
            var notifier = new ShopWiring.RecordingNotifier();
            OrderPlacement placement = new OrderPlacement(orders, notifier, clockAt(TUESDAY));

            String id = placement.place(new OrderRequest(new Pricing.Employee(), "ana@example.com", 30_000, 2));

            assertThat(orders.totals()).containsEntry(id, 51_900L); // el error corregido: sin el 5 % de los martes
            assertThat(notifier.sent()).hasSize(1);
        }

        @Test
        void validationLivesInTheRequestType() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderRequest(new Pricing.Regular(), "ana@example.com", 100, 0));
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderRequest(new Pricing.Regular(), "sin-arroba", 100, 1));
        }

        @Test
        void anyLambdaIsANotifier() {
            List<String> captured = new ArrayList<>();
            OrderPlacement placement = new OrderPlacement(new ShopWiring.InMemoryOrders(),
                    (email, id, total) -> captured.add(id), clockAt(MONDAY));
            placement.place(new OrderRequest(new Pricing.Vip(), "ana@example.com", 1_000, 1));
            assertThat(captured).containsExactly("ORD-00000001");
        }
    }

    @Nested
    class OpenClosed {

        @Test
        void eachPricingIsATypeWithItsRule() {
            assertThat(Pricing.total(new Pricing.Regular(), 30_000, 2, MONDAY)).isEqualTo(60_000);
            assertThat(Pricing.total(new Pricing.Vip(), 30_000, 2, TUESDAY)).isEqualTo(51_300);
            assertThat(Pricing.total(new Pricing.Employee(), 30_000, 2, TUESDAY)).isEqualTo(51_900); // 420 + envío
        }

        @Test
        void aSealedHierarchyMakesTheSwitchExhaustive() {
            assertThat(Pricing.label(new Pricing.Vip())).isEqualTo("Cliente VIP");
            assertThat(Pricing.class.getPermittedSubclasses()).hasSize(3); // un cuarto tipo rompe la compilación de label
        }

        @Test
        void theStringToTypeMappingIsInOnePlace() {
            assertThat(Pricing.of("VIP")).isEqualTo(new Pricing.Vip());
            assertThatIllegalArgumentException().isThrownBy(() -> Pricing.of("GOLD"));
        }
    }

    @Nested
    class LiskovSubstitution {

        @Test
        void aMutableSquareBreaksTheRectangleContract() {
            assertThat(Shapes.stretch(new Shapes.MutableRectangle(1, 1))).isEqualTo(20);
            assertThat(Shapes.stretch(new Shapes.MutableSquare(1))).isEqualTo(16); // el cliente esperaba 20
        }

        @Test
        void immutableShapesHaveNoContractToBreak() {
            Shapes.Shape stretched = new Shapes.Square(3).withWidth(5);
            assertThat(stretched).isEqualTo(new Shapes.Rectangle(5, 3)); // el tipo cambia con la forma
            assertThat(stretched.area()).isEqualTo(15);
        }

        @Test
        void theJdkItselfHasSubtypesThatBreakTheirParent() {
            List<String> immutable = List.of("a");
            assertThatThrownBy(() -> immutable.add("b")).isInstanceOf(UnsupportedOperationException.class);

            Stack<String> stack = new Stack<>(); // Stack extends Vector: deja insertar en medio de la pila
            stack.push("abajo");
            stack.push("arriba");
            stack.insertElementAt("colado", 1);
            assertThat(stack.pop()).isEqualTo("arriba");
            assertThat(stack.pop()).isEqualTo("colado");

            Date date = new Date(1_000);
            Timestamp timestamp = new Timestamp(1_000);
            assertThat(date.equals(timestamp)).isTrue();
            assertThat(timestamp.equals(date)).isFalse(); // equals no es simétrico (EJ-10)
        }
    }

    @Nested
    class InterfaceSegregationAndDemeter {

        @Test
        void aClientOfARoleInterfaceNeedsOnlyThatRole() {
            assertThat(Warehouse.reserveAll((sku, q) -> true, "CAF-0001", 3)).isEqualTo(3); // una lambda basta
            var warehouse = new Warehouse.InMemoryWarehouse().with("CAF-0001", 2);
            assertThat(Warehouse.reserveAll(warehouse, "CAF-0001", 3)).isEqualTo(2);
            assertThat(warehouse.ship("ORD-00000001")).isEqualTo("SHP-00000001");
        }

        @Test
        void tellDontAskGivesTheSameAnswerWithLessCoupling() {
            var mx = new Demeter.Customer("Ana", new Demeter.Address("Reforma 1", "MX"));
            var us = new Demeter.Customer("Bob", new Demeter.Address("Main St 1", "US"));
            List<Demeter.Order> orders = List.of(new Demeter.Order("ORD-1", mx, 100), new Demeter.Order("ORD-2", us, 50),
                    new Demeter.Order("ORD-3", mx, 25));
            assertThat(Demeter.totalShippedToTelling(orders, "MX"))
                    .isEqualTo(Demeter.totalShippedToAsking(orders, "MX"))
                    .isEqualTo(125);
        }
    }
}
