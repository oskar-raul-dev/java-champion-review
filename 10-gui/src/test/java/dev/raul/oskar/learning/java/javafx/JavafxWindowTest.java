package dev.raul.oskar.learning.java.javafx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Abre ventanas de verdad: {@code ./mvnw -f 10-gui/pom.xml test -Pwindows}. */
@Tag("window")
class JavafxWindowTest {

    @BeforeAll
    static void startToolkit() throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(ready::countDown); // una sola vez por JVM
        assertThat(ready.await(20, TimeUnit.SECONDS)).isTrue();
        Platform.setImplicitExit(false); // cerrar la última ventana no apaga JavaFX
    }

    private static <T> T onFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(20, TimeUnit.SECONDS);
    }

    private static Stage show(Scene scene) throws Exception {
        return onFx(() -> {
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.show();
            return stage;
        });
    }

    private static void close(Stage stage) throws Exception {
        onFx(() -> {
            stage.close();
            return null;
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    void theViewerLoadsFiltersAndReports() throws Exception {
        Scene scene = onFx(() -> TaskViewerFx.scene(TaskSource.sample(30, Duration.ofMillis(5))));
        Stage stage = show(scene);
        try {
            Button load = (Button) scene.lookup("#load");
            TableView<ShopTask> table = (TableView<ShopTask>) scene.lookup("#table");
            onFx(() -> {
                load.fire();
                return null;
            });
            long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
            while (onFx(load::isDisabled) || onFx(() -> table.getItems().size()) < 30) {
                assertThat(System.nanoTime()).isLessThan(deadline);
                Thread.sleep(20);
            }
            assertThat(onFx(() -> ((Label) scene.lookup("#message")).getText())).isEqualTo("30 tareas");
            onFx(() -> {
                ((TextField) scene.lookup("#filter")).setText("tazas");
                return null;
            });
            long expected = TaskSource.tasks(30).stream().filter(task -> task.matches("tazas")).count();
            assertThat(onFx(() -> table.getItems().size())).isEqualTo((int) expected);
        } finally {
            close(stage);
        }
    }

    @Test
    void touchingAVisibleNodeFromAnotherThreadFails() throws Exception {
        VBox root = onFx(() -> new VBox(new Label("hola")));
        Scene scene = onFx(() -> new Scene(root, 200, 100));
        root.getChildren().add(new Label("aún sin ventana")); // antes de mostrarse se permite
        Stage stage = show(scene);
        try {
            assertThatThrownBy(() -> root.getChildren().add(new Label("tarde")))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Not on FX application thread"); // Swing no se queja; JavaFX sí
        } finally {
            close(stage);
        }
    }

    @Test
    void aMillionRowsNeedFewCells() throws Exception {
        AtomicInteger cells = new AtomicInteger();
        ListView<Integer> list = onFx(() -> {
            ListView<Integer> view = new ListView<>(FXCollections.observableArrayList(
                    java.util.stream.IntStream.range(0, 1_000_000).boxed().toList()));
            view.setCellFactory(owner -> {
                cells.incrementAndGet();
                return new ListCell<>() {
                    @Override
                    protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : "Fila " + item); // sin limpiar las vacías, quedan textos fantasma
                    }
                };
            });
            return view;
        });
        Stage stage = show(onFx(() -> new Scene(list, 200, 300)));
        try {
            for (int target : new int[] {500_000, 999_999, 0}) {
                onFx(() -> {
                    list.scrollTo(target);
                    list.layout();
                    return null;
                });
            }
            assertThat(cells.get()).isBetween(5, 100);
        } finally {
            close(stage);
        }
    }

    @Test
    void theStyleFollowsAPseudoClass() throws Exception {
        StockBadge badge = onFx(() -> new StockBadge(20));
        Scene scene = onFx(() -> {
            Scene created = new Scene(new VBox(badge), 200, 100);
            created.getStylesheets().add(TaskViewerFx.class.getResource("taskviewer.css").toExternalForm());
            return created;
        });
        Stage stage = show(scene);
        try {
            assertThat(onFx(() -> color(badge))).isEqualTo(Color.web("#d8f3dc"));
            onFx(() -> {
                badge.setStock(2);
                badge.applyCss(); // normalmente espera al siguiente cuadro
                return null;
            });
            assertThat(onFx(() -> badge.getPseudoClassStates().contains(PseudoClass.getPseudoClass("low")))).isTrue();
            assertThat(onFx(() -> color(badge))).isEqualTo(Color.web("#ffccd5"));
            assertThat(onFx(badge::getText)).isEqualTo("2 uds.");
        } finally {
            close(stage);
        }
    }

    private static Color color(StockBadge badge) {
        return (Color) badge.getBackground().getFills().getFirst().getFill();
    }

    @Test
    void aTaskReportsCancellationAndFailureAsState() throws Exception {
        List<ShopTask> received = new CopyOnWriteArrayList<>();
        CountDownLatch first = new CountDownLatch(1);
        LoadTask slow = onFx(() -> new LoadTask(TaskSource.sample(1_000, Duration.ofMillis(20)), task -> {
            received.add(task);
            first.countDown();
        }));
        Thread thread = Thread.ofVirtual().start(slow);
        assertThat(first.await(20, TimeUnit.SECONDS)).isTrue();
        onFx(slow::cancel);
        assertThat(thread.join(Duration.ofSeconds(10))).isTrue(); // la interrupción llegó a la carga
        assertThat(onFx(slow::getMessage)).isEqualTo("Cancelado");
        assertThat(received.size()).isLessThan(1_000);

        LoadTask broken = onFx(() -> new LoadTask(listener -> {
            throw new IllegalStateException("la API no responde");
        }, task -> { }));
        Thread.ofVirtual().start(broken).join();
        assertThat(onFx(broken::getState)).isEqualTo(javafx.concurrent.Worker.State.FAILED);
        assertThat(onFx(broken::getMessage)).isEqualTo("Error: la API no responde");
    }
}
