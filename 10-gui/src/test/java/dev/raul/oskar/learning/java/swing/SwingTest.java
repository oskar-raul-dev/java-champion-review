package dev.raul.oskar.learning.java.swing;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.taskviewer.ShopTask;
import dev.raul.oskar.learning.java.taskviewer.ShopTask.Status;
import dev.raul.oskar.learning.java.taskviewer.TaskSource;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.lang.ref.WeakReference;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.TableModelEvent;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.undo.UndoManager;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SwingTest {

    private static final TaskSource NOTHING = TaskSource.sample(0, Duration.ZERO);

    private static <T> T onEdt(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private static void press(JComponent component, KeyStroke key, int condition) {
        Object name = component.getInputMap(condition).get(key);
        component.getActionMap().get(name).actionPerformed(new ActionEvent(component, ActionEvent.ACTION_PERFORMED, null));
    }

    @Nested
    class Tables {

        @Test
        void theModelTellsExactlyWhatChanged() throws Exception {
            onEdt(() -> {
                TaskTableModel model = new TaskTableModel();
                List<TableModelEvent> events = new ArrayList<>();
                model.addTableModelListener(events::add);
                model.addAll(TaskSource.tasks(3));
                model.addAll(TaskSource.tasks(2));
                assertThat(events).hasSize(2).allMatch(event -> event.getType() == TableModelEvent.INSERT);
                assertThat(events.get(1).getFirstRow()).isEqualTo(3);
                assertThat(events.get(1).getLastRow()).isEqualTo(4);
                return null;
            });
        }

        @Test
        void theViewSortsAndFiltersWithoutTouchingTheModel() throws Exception {
            onEdt(() -> {
                TaskViewerSwing viewer = new TaskViewerSwing(NOTHING);
                viewer.model().addAll(List.of(new ShopTask(1, "Empacar tazas", Status.DONE, 9),
                        new ShopTask(2, "Enviar café", Status.PENDING, 30),
                        new ShopTask(3, "Reponer tazas", Status.PENDING, 10)));
                viewer.filter().setText("tazas");
                assertThat(viewer.table().getRowCount()).isEqualTo(2);
                assertThat(viewer.model().getRowCount()).isEqualTo(3);
                assertThat(viewer.table().getValueAt(1, 1)).isEqualTo("Reponer tazas");
                // Usar el índice de la vista en el modelo es el error clásico: borrarías otra fila
                assertThat(viewer.model().task(1).title()).isEqualTo("Enviar café");
                assertThat(viewer.model().task(viewer.table().convertRowIndexToModel(1)).title()).isEqualTo("Reponer tazas");

                viewer.filter().setText("");
                viewer.table().getRowSorter().toggleSortOrder(3);
                assertThat(viewer.table().getValueAt(0, 3)).isEqualTo(9); // 9, 10, 30: como números, no como texto
                assertThat(viewer.table().getValueAt(1, 3)).isEqualTo(10);
                return null;
            });
        }

        @Test
        void aMillionRowsPaintOnlyTheVisibleOnes() throws Exception {
            onEdt(() -> {
                AtomicInteger painted = new AtomicInteger();
                JTable table = new JTable(new javax.swing.table.AbstractTableModel() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public int getRowCount() {
                        return 1_000_000;
                    }

                    @Override
                    public int getColumnCount() {
                        return 1;
                    }

                    @Override
                    public Object getValueAt(int row, int column) {
                        return row;
                    }
                });
                table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                            boolean focused, int row, int column) {
                        painted.incrementAndGet();
                        return super.getTableCellRendererComponent(t, value, selected, focused, row, column);
                    }
                });
                table.setSize(200, table.getRowHeight() * 20);
                table.doLayout();
                var g = new BufferedImage(200, table.getHeight(), BufferedImage.TYPE_INT_RGB).createGraphics();
                g.setClip(0, 0, 200, table.getHeight()); // lo que se ve por la ventanilla del JScrollPane
                table.paint(g);
                assertThat(painted.get()).isBetween(20, 25);
                return null;
            });
        }
    }

    @Nested
    class Threads {

        @Test
        void aWorkerUsesEachThreadForItsJob() throws Exception {
            List<Boolean> loading = new CopyOnWriteArrayList<>();
            List<Boolean> showing = new CopyOnWriteArrayList<>();
            BlockingQueue<String> end = new LinkedBlockingQueue<>();
            TaskSource source = listener -> TaskSource.sample(50, Duration.ofMillis(1)).load((task, done, total) -> {
                loading.add(SwingUtilities.isEventDispatchThread());
                listener.loaded(task, done, total);
            });
            LoadWorker worker = new LoadWorker(source,
                    tasks -> tasks.forEach(task -> showing.add(SwingUtilities.isEventDispatchThread())), end::add);
            worker.execute();
            assertThat(end.poll(10, TimeUnit.SECONDS)).isEqualTo("50 tareas");
            assertThat(loading).hasSize(50).containsOnly(false);
            assertThat(showing).hasSize(50).containsOnly(true);
        }

        @Test
        void cancellingInterruptsTheLoad() throws Exception {
            CountDownLatch started = new CountDownLatch(1);
            CountDownLatch interrupted = new CountDownLatch(1);
            BlockingQueue<String> end = new LinkedBlockingQueue<>();
            LoadWorker worker = new LoadWorker(listener -> {
                started.countDown();
                try {
                    Thread.sleep(Duration.ofMinutes(1));
                } catch (InterruptedException e) {
                    interrupted.countDown();
                    throw e;
                }
            }, tasks -> { }, end::add);
            worker.execute();
            assertThat(started.await(10, TimeUnit.SECONDS)).isTrue();
            worker.cancel(true);
            assertThat(interrupted.await(10, TimeUnit.SECONDS)).isTrue();
            assertThat(end.poll(10, TimeUnit.SECONDS)).isEqualTo("Cancelado");
        }

        @Test
        void anErrorInTheBackgroundOnlyShowsUpInGet() throws Exception {
            BlockingQueue<String> end = new LinkedBlockingQueue<>();
            new LoadWorker(listener -> {
                throw new IllegalStateException("la base no responde");
            }, tasks -> { }, end::add).execute();
            assertThat(end.poll(10, TimeUnit.SECONDS)).isEqualTo("Error: la base no responde");
        }

        @Test
        void theGuardCatchesWhoeverTouchesSwingFromOutside() throws Exception {
            List<String> violations = new CopyOnWriteArrayList<>();
            RepaintManager original = RepaintManager.currentManager(null);
            RepaintManager.setCurrentManager(new EdtGuard(e -> violations.add(e.getMessage())));
            try {
                JLabel label = onEdt(() -> new JLabel("antes"));
                onEdt(() -> {
                    label.setText("bien");
                    return null;
                });
                assertThat(violations).isEmpty();
                label.setText("mal"); // desde el hilo de la prueba: a menudo funciona, y por eso cuesta encontrarlo
                assertThat(violations).isNotEmpty().allMatch(message -> message.startsWith("JLabel tocado desde"));
            } finally {
                RepaintManager.setCurrentManager(original);
            }
        }
    }

    @Nested
    class Text {

        @Test
        void aDocumentFilterAlsoStopsWhatIsPasted() throws Exception {
            onEdt(() -> {
                JTextField field = new JTextField();
                ((AbstractDocument) field.getDocument()).setDocumentFilter(new SkuFilter());
                field.replaceSelection("caf-0001"); // lo que hace "pegar"
                assertThat(field.getText()).isEqualTo("CAF-0001");
                field.replaceSelection("9");
                assertThat(field.getText()).isEqualTo("CAF-0001");
                field.setText("no es un sku");
                assertThat(field.getText()).isEqualTo("CAF-0001"); // el cambio se rechaza entero
                return null;
            });
        }

        @Test
        void undoRecordsEditsOfTheDocument() throws Exception {
            onEdt(() -> {
                JTextField field = new JTextField();
                UndoManager undo = new UndoManager();
                field.getDocument().addUndoableEditListener(undo);
                field.replaceSelection("café");
                field.replaceSelection(" molido");
                undo.undo();
                assertThat(field.getText()).isEqualTo("café");
                undo.redo();
                assertThat(field.getText()).isEqualTo("café molido");
                undo.undo();
                field.replaceSelection(" en grano");
                assertThat(undo.canRedo()).isFalse(); // editar después de deshacer borra el futuro
                return null;
            });
        }
    }

    @Nested
    class Architecture {

        @Test
        void twoViewsShareOneModel() throws Exception {
            onEdt(() -> {
                TaskTableModel model = new TaskTableModel();
                JTable one = new JTable(model);
                JTable other = new JTable(model);
                model.addAll(TaskSource.tasks(4));
                assertThat(one.getRowCount()).isEqualTo(other.getRowCount()).isEqualTo(4);
                return null;
            });
        }

        @Test
        void theLookIsAnObjectThatCanBeSwapped() throws Exception {
            onEdt(() -> {
                var original = UIManager.getLookAndFeel();
                try {
                    UIManager.setLookAndFeel(new MetalLookAndFeel());
                    JLabel label = new JLabel("hola");
                    var metal = label.getUI();
                    UIManager.setLookAndFeel(new NimbusLookAndFeel());
                    assertThat(label.getUI()).isSameAs(metal); // los componentes que ya existían no se enteran
                    SwingUtilities.updateComponentTreeUI(label);
                    assertThat(label.getUI()).isNotSameAs(metal);
                } finally {
                    UIManager.setLookAndFeel(original);
                }
                return null;
            });
        }

        @Test
        void oneActionServesTheButtonAndTheKey() throws Exception {
            BlockingQueue<Integer> loads = new LinkedBlockingQueue<>();
            TaskViewerSwing viewer = onEdt(() -> new TaskViewerSwing(listener -> loads.add(1)));
            onEdt(() -> {
                press(viewer.panel(), KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
                assertThat(viewer.loadAction().isEnabled()).isFalse();
                assertThat(viewer.cancelAction().isEnabled()).isTrue();
                return null;
            });
            assertThat(loads.poll(10, TimeUnit.SECONDS)).isEqualTo(1);
        }

        @Test
        void theWholePanelPaintsWithoutAWindow() throws Exception {
            BufferedImage image = onEdt(() -> {
                TaskViewerSwing viewer = new TaskViewerSwing(NOTHING);
                viewer.model().addAll(TaskSource.tasks(30));
                viewer.panel().setSize(600, 400);
                layOut(viewer.panel());
                BufferedImage result = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
                viewer.panel().printAll(result.getGraphics());
                return result;
            });
            assertThat(java.util.Arrays.stream(image.getRGB(0, 0, 600, 400, null, 0, 600)).distinct().count())
                    .isGreaterThan(10); // hay texto, bordes y colores: no es una imagen lisa
        }

        private static void layOut(Container container) {
            container.doLayout(); // sin ventana, nadie lo pide por nosotros
            for (Component child : container.getComponents()) {
                if (child instanceof Container inner) {
                    layOut(inner);
                }
            }
        }

        @Test
        void aLongLivedModelKeepsDeadViewsAlive() throws Exception {
            TableModel shared = new DefaultTableModel(1, 1); // vive lo que la aplicación
            WeakReference<JTable> leaked = new WeakReference<>(onEdt(() -> new JTable(shared)));
            WeakReference<JTable> released = onEdt(() -> {
                JTable table = new JTable(shared);
                table.setModel(new DefaultTableModel()); // se da de baja como listener
                return new WeakReference<>(table);
            });
            for (int i = 0; i < 50 && released.get() != null; i++) {
                System.gc();
                onEdt(() -> null);
                Thread.sleep(20);
            }
            assertThat(released.get()).isNull();
            assertThat(leaked.get()).isNotNull(); // la lista de listeners del modelo la retiene
        }

        @Test
        void aWorkerIsUsedOnce() throws Exception {
            BlockingQueue<String> end = new LinkedBlockingQueue<>();
            LoadWorker worker = new LoadWorker(NOTHING, tasks -> { }, end::add);
            worker.execute();
            assertThat(end.poll(10, TimeUnit.SECONDS)).isEqualTo("0 tareas");
            worker.execute(); // no hace nada, y no avisa
            assertThat(end.poll(300, TimeUnit.MILLISECONDS)).isNull();
        }
    }
}
