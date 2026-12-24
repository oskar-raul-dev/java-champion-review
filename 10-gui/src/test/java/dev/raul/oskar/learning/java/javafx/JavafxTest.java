package dev.raul.oskar.learning.java.javafx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.ShopTask.Status;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Propiedades, enlaces y colecciones: funcionan sin arrancar JavaFX. Lo que abre ventanas está en {@code JavafxWindowTest}. */
class JavafxTest {

    private static void collect(WeakReference<?> reference) throws InterruptedException {
        for (int i = 0; i < 50 && reference.get() != null; i++) {
            System.gc();
            Thread.sleep(20);
        }
    }

    @Nested
    class PropertiesAndBindings {

        @Test
        void aBindingIsLazy() {
            IntegerProperty price = new SimpleIntegerProperty(100);
            AtomicInteger calculations = new AtomicInteger();
            var total = Bindings.createIntegerBinding(() -> {
                calculations.incrementAndGet();
                return price.get() * 2;
            }, price);
            price.set(110);
            price.set(120);
            assertThat(calculations).hasValue(0); // nadie ha preguntado
            assertThat(total.get()).isEqualTo(240);
            assertThat(total.get()).isEqualTo(240);
            assertThat(calculations).hasValue(1); // y lo recuerda hasta el próximo cambio
        }

        @Test
        void aChangeListenerMakesItEager() {
            IntegerProperty price = new SimpleIntegerProperty(100);
            AtomicInteger calculations = new AtomicInteger();
            var total = Bindings.createIntegerBinding(() -> {
                calculations.incrementAndGet();
                return price.get() * 2;
            }, price);
            total.addListener((property, before, now) -> { }); // necesita el valor nuevo: obliga a calcular
            int start = calculations.get();
            price.set(110);
            price.set(120);
            assertThat(calculations.get() - start).isEqualTo(2);
        }

        @Test
        void anInvalidationListenerIsToldOnceUntilSomeoneReads() {
            IntegerProperty stock = new SimpleIntegerProperty(10);
            AtomicInteger invalidations = new AtomicInteger();
            stock.addListener((InvalidationListener) property -> invalidations.incrementAndGet());
            stock.set(9);
            stock.set(8);
            assertThat(invalidations).hasValue(1); // ya sabe que el valor es viejo
            assertThat(stock.get()).isEqualTo(8);
            stock.set(7);
            assertThat(invalidations).hasValue(2);
        }

        @Test
        void aBoundPropertyCannotBeSet() {
            StringProperty label = new SimpleStringProperty();
            StringProperty name = new SimpleStringProperty("café");
            label.bind(name);
            assertThatThrownBy(() -> label.set("té")).isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("bound value cannot be set");

            StringProperty field = new SimpleStringProperty("otro");
            field.bindBidirectional(name); // al enlazar, gana el valor del argumento
            assertThat(field.get()).isEqualTo("café");
            field.set("té");
            assertThat(name.get()).isEqualTo("té");
        }

        @Test
        void aBindingNobodyKeepsDisappears() throws Exception {
            IntegerProperty price = new SimpleIntegerProperty(100);
            List<Number> seen = new ArrayList<>();
            WeakReference<NumberBinding> total = new WeakReference<>(price.multiply(2));
            total.get().addListener((property, before, now) -> seen.add(now));
            price.set(110);
            assertThat(seen).containsExactly(220);
            collect(total); // el binding observa a price con una referencia débil, y nosotros no lo guardamos
            assertThat(total.get()).isNull();
            price.set(120);
            assertThat(seen).containsExactly(220); // el listener dejó de sonar, sin ningún error
        }

        @Test
        void aNormalListenerLeaksAndAWeakOneDoesNot() throws Exception {
            class View {
                final javafx.beans.value.ChangeListener<Number> listener = (property, before, now) -> touch();

                void touch() {
                }
            }
            IntegerProperty global = new SimpleIntegerProperty(); // vive lo que la aplicación
            View leaking = new View();
            global.addListener(leaking.listener);
            View careful = new View();
            global.addListener(new WeakChangeListener<>(careful.listener));
            WeakReference<View> leaked = new WeakReference<>(leaking);
            WeakReference<View> released = new WeakReference<>(careful);
            leaking = null;
            careful = null;
            collect(released);
            assertThat(released.get()).isNull();
            assertThat(leaked.get()).isNotNull();
        }
    }

    @Nested
    class Collections {

        @Test
        void changesArriveInGroups() {
            ObservableList<String> skus = FXCollections.observableArrayList("A", "B", "C");
            List<String> log = new ArrayList<>();
            skus.addListener((ListChangeListener<String>) change -> {
                while (change.next()) { // un aviso puede traer varios cambios; sin next() es un error
                    log.add("+" + change.getAddedSubList() + " -" + change.getRemoved());
                }
            });
            skus.addAll("D", "E");
            skus.removeAll("A", "C"); // dos huecos separados, un solo aviso
            assertThat(log).containsExactly("+[D, E] -[]", "+[] -[A]", "+[] -[C]");
        }

        @Test
        void aListOnlyNoticesItsElementsWithAnExtractor() {
            IntegerProperty stock = new SimpleIntegerProperty(10);
            AtomicInteger plain = new AtomicInteger();
            AtomicInteger watching = new AtomicInteger();
            ObservableList<IntegerProperty> blind = FXCollections.observableArrayList();
            ObservableList<IntegerProperty> aware =
                    FXCollections.observableArrayList(property -> new javafx.beans.Observable[] {property});
            blind.add(stock);
            aware.add(stock);
            blind.addListener((ListChangeListener<IntegerProperty>) change -> plain.incrementAndGet());
            aware.addListener((ListChangeListener<IntegerProperty>) change -> watching.incrementAndGet());
            stock.set(3);
            assertThat(plain).hasValue(0);
            assertThat(watching).hasValue(1);
        }
    }

    @Nested
    class ViewModel {

        private final TaskViewerModel model = new TaskViewerModel();

        @Test
        void theWholeScreenIsTestedWithoutAScreen() {
            model.setAll(List.of(new ShopTask(1, "Empacar tazas", Status.DONE, 9),
                    new ShopTask(2, "Enviar café", Status.PENDING, 30),
                    new ShopTask(3, "Reponer tazas", Status.PENDING, 10)));
            assertThat(model.summary().get()).isEqualTo("3 de 3 tareas · 49 min");
            model.filterProperty().set("tazas");
            assertThat(model.summary().get()).isEqualTo("2 de 3 tareas · 19 min");
            model.visible().setComparator(Comparator.comparing(ShopTask::minutes).reversed());
            assertThat(model.visible()).extracting(ShopTask::id).containsExactly(3, 1);
            model.add(new ShopTask(4, "Lavar tazas", Status.PENDING, 60));
            assertThat(model.visible()).extracting(ShopTask::id).containsExactly(4, 3, 1); // entra ya filtrada y en su sitio
        }

        @Test
        void theVisibleListIsReadOnly() {
            model.setAll(TaskSource.tasks(3));
            assertThatThrownBy(() -> model.visible().add(TaskSource.tasks(1).getFirst()))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }
}
