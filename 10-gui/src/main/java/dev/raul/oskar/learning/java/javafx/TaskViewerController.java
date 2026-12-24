package dev.raul.oskar.learning.java.javafx;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.ShopTask.Status;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.util.List;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Une el FXML con el modelo. Casi todo son enlaces: no hay código que "actualice la pantalla". */
public final class TaskViewerController {

    private final TaskViewerModel model = new TaskViewerModel();
    private final TaskSource source;
    private LoadTask current;

    // FXMLLoader los pone por reflexión, buscando el mismo fx:id
    @FXML private TextField filter;
    @FXML private Button load;
    @FXML private Button cancel;
    @FXML private TableView<ShopTask> table;
    @FXML private TableColumn<ShopTask, Number> id;
    @FXML private TableColumn<ShopTask, String> title;
    @FXML private TableColumn<ShopTask, Status> status;
    @FXML private TableColumn<ShopTask, Number> minutes;
    @FXML private Label message;
    @FXML private Label summary;
    @FXML private ProgressBar progress;

    public TaskViewerController(TaskSource source) {
        this.source = source; // aquí los campos @FXML todavía son null
    }

    /** Se llama cuando los campos ya están puestos. */
    @FXML
    private void initialize() {
        model.filterProperty().bind(filter.textProperty());
        summary.textProperty().bind(model.summary());
        table.setItems(model.visible());
        model.visible().comparatorProperty().bind(table.comparatorProperty()); // si no, la cabecera no ordena
        id.setCellValueFactory(cell -> new ReadOnlyIntegerWrapper(cell.getValue().id()));
        title.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().title()));
        status.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().status()));
        minutes.setCellValueFactory(cell -> new ReadOnlyIntegerWrapper(cell.getValue().minutes()));
        cancel.setDisable(true);
    }

    @FXML
    private void load() {
        model.setAll(List.of());
        current = new LoadTask(source, model::add);
        message.textProperty().bind(current.messageProperty());
        progress.progressProperty().bind(current.progressProperty());
        load.disableProperty().bind(current.runningProperty());
        cancel.disableProperty().bind(current.runningProperty().not());
        Thread.ofVirtual().name("carga").start(current);
    }

    @FXML
    private void cancel() {
        current.cancel();
    }
}
