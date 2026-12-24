package dev.raul.oskar.learning.java.swing;

import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

/** El visor de tareas con Swing. Se arma como un panel, sin ventana: así se puede probar y meter en cualquier sitio. */
public final class TaskViewerSwing {

    private final TaskSource source;
    private final TaskTableModel model = new TaskTableModel();
    private final JTable table = new JTable(model);
    private final TableRowSorter<TaskTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField filter = new JTextField(20);
    private final JLabel status = new JLabel("Sin datos");
    private final JProgressBar progress = new JProgressBar(0, 100);
    private final JPanel panel = new JPanel(new BorderLayout(8, 8));
    private final Action load = action("Cargar", this::load);
    private final Action cancel = action("Cancelar", this::cancel);
    private LoadWorker worker;

    public TaskViewerSwing(TaskSource source) {
        this.source = source;
        table.setRowSorter(sorter); // ordenar y filtrar es de la vista: el modelo no se entera
        table.setDefaultRenderer(Integer.class, new MinutesRenderer());
        int[] widths = {40, 260, 90, 70}; // si no, las cuatro columnas miden lo mismo y los títulos se cortan
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        filter.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                // solo cambios de estilo: un campo de texto simple no los tiene
            }
        });
        cancel.setEnabled(false);

        Box top = Box.createHorizontalBox();
        top.add(new JLabel("Filtro: "));
        top.add(filter);
        top.add(new JButton(load)); // el texto y si está activo salen del Action
        top.add(new JButton(cancel));
        Box bottom = Box.createHorizontalBox();
        bottom.add(status);
        bottom.add(Box.createHorizontalGlue());
        bottom.add(progress);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        // F5 funciona con el foco en cualquier componente de la ventana; un KeyListener solo oiría al que tiene el foco
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "load");
        panel.getActionMap().put("load", load);
    }

    private static Action action(String name, Runnable body) {
        return new AbstractAction(name) {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent event) {
                body.run();
            }
        };
    }

    private void load() {
        model.clear();
        load.setEnabled(false); // un mismo Action en el botón y en F5: se desactivan los dos
        cancel.setEnabled(true);
        worker = new LoadWorker(source, model::addAll, message -> {
            status.setText(message);
            load.setEnabled(true);
            cancel.setEnabled(false);
        });
        worker.addPropertyChangeListener(event -> {
            if (event.getPropertyName().equals("progress")) {
                progress.setValue((Integer) event.getNewValue());
            }
        });
        worker.execute(); // un SwingWorker se usa una sola vez
    }

    private void cancel() {
        worker.cancel(true); // interrumpe el hilo de la carga
    }

    private void applyFilter() {
        String text = filter.getText();
        sorter.setRowFilter(new RowFilter<TaskTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends TaskTableModel, ? extends Integer> entry) {
                return entry.getModel().task(entry.getIdentifier()).matches(text);
            }
        });
    }

    public JPanel panel() {
        return panel;
    }

    JTable table() {
        return table;
    }

    TaskTableModel model() {
        return model;
    }

    JTextField filter() {
        return filter;
    }

    JLabel status() {
        return status;
    }

    Action loadAction() {
        return load;
    }

    Action cancelAction() {
        return cancel;
    }

    /** Un solo componente que se reconfigura y se estampa en cada celda visible: por eso siempre se ponen los dos colores. */
    private static final class MinutesRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused,
                int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setHorizontalAlignment(RIGHT);
            boolean late = table.convertColumnIndexToModel(column) == 3 && (Integer) value > 45;
            setForeground(late ? Color.RED : selected ? table.getSelectionForeground() : table.getForeground());
            return this;
        }
    }
}
