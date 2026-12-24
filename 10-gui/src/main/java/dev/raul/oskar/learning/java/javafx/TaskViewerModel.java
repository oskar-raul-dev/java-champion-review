package dev.raul.oskar.learning.java.javafx;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import java.util.List;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.binding.StringExpression;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

/**
 * El ViewModel de MVVM: todo lo que la vista enseña, sin ningún nodo. Se prueba sin ventana y sin arrancar JavaFX.
 */
public final class TaskViewerModel {

    private final ObservableList<ShopTask> tasks = FXCollections.observableArrayList();
    private final StringProperty filter = new SimpleStringProperty("");
    private final FilteredList<ShopTask> filtered = new FilteredList<>(tasks);
    private final SortedList<ShopTask> visible = new SortedList<>(filtered); // tres vistas de una sola lista
    private final IntegerBinding minutes = Bindings.createIntegerBinding(
            () -> filtered.stream().mapToInt(ShopTask::minutes).sum(), filtered); // se recalcula cuando cambia filtered
    private final StringExpression summary =
            Bindings.format("%d de %d tareas · %d min", Bindings.size(filtered), Bindings.size(tasks), minutes);

    public TaskViewerModel() {
        filtered.predicateProperty().bind(Bindings.createObjectBinding(() -> {
            String text = filter.get();
            return task -> task.matches(text);
        }, filter));
    }

    public void add(ShopTask task) {
        tasks.add(task);
    }

    public void setAll(List<ShopTask> newTasks) {
        tasks.setAll(newTasks); // un solo aviso, no uno por tarea
    }

    public StringProperty filterProperty() {
        return filter;
    }

    /** Para la tabla, que le enlaza su comparador. Es de solo lectura: las altas van por {@link #add}. */
    public SortedList<ShopTask> visible() {
        return visible;
    }

    public StringExpression summary() {
        return summary;
    }
}
