package dev.raul.oskar.learning.java.oop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Cada trampa de la lección {@code oop}, demostrada con una prueba.
 */
class OopTest {

    @Nested
    class Initialization {

        @Test
        void orderOfInitializationAndTheOverriddenMethodTrap() {
            InitOrder.reset();
            List<String> log = InitOrder.createChild();
            // Los bloques static solo corren la primera vez que se inicializa la clase: si otra prueba ya creó
            // un Child, no aparecen. Por eso se comparan los pasos de instancia.
            assertThat(log).endsWith(
                    "Parent field",
                    "Parent instance block",
                    "Parent constructor",
                    "Child describe name=null",   // ¡el campo de Child aún no se inicializa!
                    "Child field",
                    "Child instance block",
                    "Child constructor");
        }

        @Test
        void staticBlocksRunOnceAndParentFirst() {
            InitOrder.reset();
            InitOrder.createChild();
            List<String> second = InitOrder.createChild();
            assertThat(second).doesNotContain("Parent static", "Child static");
        }
    }

    @Nested
    class NestedClasses {

        @Test
        void innerClassThatUsesTheOuterInstanceKeepsAHiddenReference() {
            assertThat(Nesting.syntheticFields(Nesting.UsesOuter.class)).containsExactly("this$0");
        }

        @Test
        void sinceJavac18UnusedOuterReferencesAreOmitted() {
            assertThat(Nesting.syntheticFields(Nesting.IgnoresOuter.class)).isEmpty();
            assertThat(Nesting.syntheticFields(Nesting.Nested.class)).isEmpty();
        }

        @Test
        void anonymousClassCopiesCapturedLocals() {
            StringBuilder out = new StringBuilder();
            Runnable r = Nesting.anonymousCapturing("hola", out);
            r.run();
            assertThat(out).hasToString("hola");
            assertThat(Nesting.syntheticFields(r.getClass())).contains("val$message", "val$out");
        }
    }

    @Nested
    class InterfaceDefaults {

        @Test
        void diamondMustBeResolvedExplicitly() {
            assertThat(new Defaults.SeasonalDiscount().describe())
                    .isEqualTo("descuento 15% + promoción de temporada");
        }

        @Test
        void staticFactoryOnAnInterface() {
            assertThat(Defaults.Discount.of(10).describe()).isEqualTo("descuento 10%");
        }
    }

    @Nested
    class EqualsContract {

        @Test
        void inheritanceBreaksSymmetry() {
            var p = new Points.Point(1, 2);
            var cp = new Points.ColorPoint(1, 2, "rojo");
            assertThat(p.equals(cp)).isTrue();
            assertThat(cp.equals(p)).isFalse(); // asimétrico: viola el contrato
        }

        @Test
        void asymmetricEqualsConfusesCollections() {
            var p = new Points.Point(1, 2);
            var cp = new Points.ColorPoint(1, 2, "rojo");
            List<Points.Point> list = new ArrayList<>(List.of(cp));
            // ArrayList.contains(o) llama o.equals(elemento): el resultado depende de quién es el argumento.
            assertThat(list.contains(p)).isTrue();                              // p.equals(cp)
            assertThat(new ArrayList<>(List.of(p)).contains(cp)).isFalse();     // cp.equals(p)
        }

        @Test
        void compositionAndRecordsKeepTheContract() {
            var a = new Points.ColoredPoint(new Points.PointRecord(1, 2), "rojo");
            var b = new Points.ColoredPoint(new Points.PointRecord(1, 2), "rojo");
            assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
            assertThat(a.point()).isNotEqualTo(a); // un punto no es igual a un punto con color
            assertThat(a).hasToString("ColoredPoint[point=PointRecord[x=1, y=2], color=rojo]");
        }

        @Test
        void mutableKeyDisappearsFromAHashSet() {
            var key = new Points.MutableKey(1);
            Set<Points.MutableKey> set = new HashSet<>(Set.of(key));
            key.setValue(2);
            assertThat(set.contains(key)).isFalse();            // busca en el cubo de 2; está en el de 1
            assertThat(set).hasSize(1);                          // sigue ahí: fuga
            assertThat(set.remove(key)).isFalse();               // y no se puede quitar
        }

        @Test
        void entityWithGeneratedIdChangesItsHashCodeOnPersist() {
            var customer = new Points.CustomerEntity("ana@correo.mx");
            Set<Points.CustomerEntity> set = new HashSet<>(Set.of(customer));
            customer.assignId(1001);
            assertThat(set.contains(customer)).isFalse();
            // Además, dos entidades nuevas (id null) son "iguales" entre sí:
            assertThat(new Points.CustomerEntity("a@x.mx")).isEqualTo(new Points.CustomerEntity("b@x.mx"));
        }
    }

    @Nested
    class ModernModeling {

        private final Shop.OrderLine line = new Shop.OrderLine("ELE-0042", 2, 129_900);

        @Test
        void typedIdsValidateAndFormat() {
            assertThat(new Shop.OrderId(42)).hasToString("ORD-00000042");
            assertThatThrownBy(() -> new Shop.OrderId(0)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void recordsAreValueBasedMapKeys() {
            Map<Shop.OrderId, String> owners = Map.of(new Shop.OrderId(42), "Ana");
            assertThat(owners.get(new Shop.OrderId(42))).isEqualTo("Ana");
        }

        @Test
        void placeValidatesInvariants() {
            var order = Shop.Order.place(new Shop.OrderId(1), new Shop.CustomerId(7), List.of(line));
            assertThat(order.status()).isEqualTo(Shop.OrderStatus.PLACED);
            assertThat(order.totalCents()).isEqualTo(259_800);
            assertThatThrownBy(() -> Shop.Order.place(new Shop.OrderId(1), new Shop.CustomerId(7), List.of()))
                    .hasMessageContaining("al menos una línea");
            assertThatThrownBy(() -> new Shop.OrderLine("ELE-0042", 0, 100)).hasMessageContaining("cantidad no positiva");
        }

        @Test
        void canonicalConstructorCopiesTheLines() {
            List<Shop.OrderLine> lines = new ArrayList<>(List.of(line));
            var order = Shop.Order.place(new Shop.OrderId(1), new Shop.CustomerId(7), lines);
            lines.clear();
            assertThat(order.lines()).hasSize(1);
            assertThatThrownBy(() -> order.lines().add(line)).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void enumConstantsCarryTheirTransitions() {
            var order = Shop.Order.place(new Shop.OrderId(1), new Shop.CustomerId(7), List.of(line));
            var paid = order.moveTo(Shop.OrderStatus.RESERVED).moveTo(Shop.OrderStatus.PAID);
            assertThat(paid.status()).isEqualTo(Shop.OrderStatus.PAID);
            var shipped = paid.moveTo(Shop.OrderStatus.SHIPPED);
            assertThatThrownBy(() -> shipped.moveTo(Shop.OrderStatus.CANCELLED))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("ORD-00000001: SHIPPED → CANCELLED no está permitido");
            assertThat(Shop.OrderStatus.PLACED.getClass()).isNotEqualTo(Shop.OrderStatus.class); // cuerpo por constante
        }

        @Test
        void sealedHierarchyWithExhaustiveSwitch() {
            assertThat(Shop.feeCents(new Shop.Card("4242"), 10_000)).isEqualTo(350);
            assertThat(Shop.feeCents(new Shop.Transfer("0123"), 10_000)).isEqualTo(500);
            assertThat(Shop.feeCents(new Shop.Cash(), 10_000)).isZero();
            assertThat(Shop.PaymentMethod.class.isSealed()).isTrue();
            assertThat(Shop.PaymentMethod.class.getPermittedSubclasses()).hasSize(3);
        }

        @Test
        void enumMapKeepsDeclarationOrder() {
            var placed = Shop.Order.place(new Shop.OrderId(1), new Shop.CustomerId(7), List.of(line));
            var paid = placed.moveTo(Shop.OrderStatus.RESERVED).moveTo(Shop.OrderStatus.PAID);
            var counts = Shop.countByStatus(List.of(paid, placed, placed));
            assertThat(counts).containsExactly(Map.entry(Shop.OrderStatus.PLACED, 2), Map.entry(Shop.OrderStatus.PAID, 1));
        }
    }
}
