package dev.raul.oskar.learning.java.swing;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Los datos de la tabla, sin nada de la vista. Quien los cambia avisa, y la {@code JTable} repinta solo eso. */
public final class TaskTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final List<String> COLUMNS = List.of("#", "Tarea", "Estado", "Minutos");

    private final transient List<ShopTask> tasks = new ArrayList<>();

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.size();
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS.get(column);
    }

    /** Decide el renderer y el orden: con {@code Object}, 10 iría antes que 9. */
    @Override
    public Class<?> getColumnClass(int column) {
        return column == 0 || column == 3 ? Integer.class : column == 2 ? ShopTask.Status.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        ShopTask task = tasks.get(row);
        return switch (column) {
            case 0 -> task.id();
            case 1 -> task.title();
            case 2 -> task.status();
            case 3 -> task.minutes();
            default -> throw new IndexOutOfBoundsException(column);
        };
    }

    public ShopTask task(int row) {
        return tasks.get(row);
    }

    public void addAll(List<ShopTask> added) {
        if (!added.isEmpty()) {
            int first = tasks.size();
            tasks.addAll(added);
            fireTableRowsInserted(first, tasks.size() - 1); // más preciso que fireTableDataChanged, que pierde la selección
        }
    }

    public void clear() {
        tasks.clear();
        fireTableDataChanged();
    }
}
