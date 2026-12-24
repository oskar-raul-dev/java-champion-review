package dev.raul.oskar.learning.java.awt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.InvocationEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AwtTest {

    private static Component box(int width, int height) {
        Component component = new Container();
        component.setPreferredSize(new Dimension(width, height));
        return component;
    }

    @Nested
    class Layouts {

        private final Container container = new Container();

        @Test
        void columnsDependOnTheWidth() {
            container.setLayout(new ColumnsLayout(100, 10));
            for (int i = 0; i < 5; i++) {
                container.add(box(100, 40));
            }
            container.setSize(320, 400); // caben tres
            container.doLayout();
            assertThat(container.getComponent(2).getBounds()).isEqualTo(new java.awt.Rectangle(220, 0, 100, 40));
            assertThat(container.getComponent(3).getLocation()).isEqualTo(new java.awt.Point(0, 50));
            assertThat(container.getPreferredSize().height).isEqualTo(90);

            container.setSize(120, 400); // cabe una
            container.doLayout();
            assertThat(container.getComponent(4).getY()).isEqualTo(4 * 50);
        }

        @Test
        void nothingHasASizeUntilItIsLaidOut() {
            container.setLayout(new BorderLayout());
            Component north = box(10, 20);
            Component center = box(10, 10);
            container.add(north, BorderLayout.NORTH);
            container.add(center, BorderLayout.CENTER);
            assertThat(center.getWidth()).isZero();
            container.setSize(200, 100);
            container.doLayout();
            assertThat(north.getSize()).isEqualTo(new Dimension(200, 20)); // respeta el alto y estira el ancho
            assertThat(center.getSize()).isEqualTo(new Dimension(200, 80)); // el centro se queda con el resto
        }

        @Test
        void borderLayoutKeepsOneComponentPerZone() {
            container.setLayout(new BorderLayout());
            container.add(box(1, 1));
            Component second = box(1, 1);
            container.add(second); // sin zona es CENTER, y tapa al anterior
            assertThat(((BorderLayout) container.getLayout()).getLayoutComponent(BorderLayout.CENTER)).isSameAs(second);
            assertThat(container.getComponentCount()).isEqualTo(2); // el primero sigue ahí, sin sitio
        }
    }

    @Nested
    class Events {

        @Test
        void listenersReceiveWhatIsDispatched() {
            Component component = box(100, 100);
            List<String> clicks = new ArrayList<>();
            component.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    clicks.add(event.getX() + "," + event.getY());
                }
            });
            component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_CLICKED, 0, 0, 7, 9, 1, false));
            component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_PRESSED, 0, 0, 1, 1, 1, false));
            assertThat(clicks).containsExactly("7,9");
        }

        @Test
        void oneThreadRunsEverythingInOrder() throws Exception {
            List<String> order = new CopyOnWriteArrayList<>();
            EventQueue.invokeLater(() -> {
                order.add("primero");
                EventQueue.invokeLater(() -> order.add("tercero")); // va a la cola, no se ejecuta ya
                order.add("segundo");
            });
            EventQueue.invokeAndWait(() -> { });
            EventQueue.invokeAndWait(() -> assertThat(EventQueue.isDispatchThread()).isTrue());
            assertThat(order).containsExactly("primero", "segundo", "tercero");
        }

        @Test
        void waitingForTheEventThreadFromItselfIsAnError() throws Exception {
            BlockingQueue<Throwable> errors = new LinkedBlockingQueue<>();
            EventQueue.invokeAndWait(() -> {
                try {
                    EventQueue.invokeAndWait(() -> { });
                } catch (Error | InterruptedException | InvocationTargetException e) {
                    errors.add(e); // sería un deadlock: AWT lo detecta
                }
            });
            assertThat(errors.poll(5, TimeUnit.SECONDS)).isInstanceOf(Error.class);
        }

        @Test
        void aSlowListenerIsCaught() throws Exception {
            BlockingQueue<AWTEvent> slow = new LinkedBlockingQueue<>();
            SlowEvents queue = SlowEvents.install(Duration.ofMillis(100), (event, time) -> slow.add(event));
            try {
                EventQueue.invokeAndWait(() -> { });
                EventQueue.invokeAndWait(() -> {
                    try {
                        Thread.sleep(300); // una consulta en el hilo de eventos: la ventana estaría congelada
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                assertThat(slow.poll(5, TimeUnit.SECONDS)).isInstanceOf(InvocationEvent.class);
                assertThat(slow).isEmpty();
            } finally {
                queue.close();
            }
        }
    }

    @Nested
    class PaintingAndPrinting {

        @Test
        void aComponentPaintsWhereverYouTellIt() {
            Component square = new Component() {
                private static final long serialVersionUID = 1L;

                @Override
                public void paint(Graphics g) {
                    g.setColor(Color.RED);
                    g.fillRect(0, 0, getWidth() / 2, getHeight());
                }
            };
            square.setSize(10, 10);
            BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
            square.paint(image.getGraphics()); // el mismo código para pantalla, imagen o impresora
            assertThat(new Color(image.getRGB(2, 5))).isEqualTo(Color.RED);
            assertThat(new Color(image.getRGB(8, 5))).isEqualTo(Color.BLACK);
        }

        @Test
        void onAHiDpiScreenOnePointIsSeveralPixels() {
            BufferedImage image = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.scale(2, 2); // lo que hace AWT en una pantalla al 200 % [9]
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 5, 5);
            g.dispose();
            assertThat(new Color(image.getRGB(9, 9))).isEqualTo(Color.WHITE);
            assertThat(new Color(image.getRGB(10, 10))).isEqualTo(Color.BLACK);

            var icon = new BaseMultiResolutionImage(new BufferedImage(16, 16, 1), new BufferedImage(32, 32, 1));
            assertThat(icon.getResolutionVariant(32, 32).getWidth(null)).isEqualTo(32); // el icono que toca
            assertThat(icon.getWidth(null)).isEqualTo(16);
        }

        @Test
        void printingAsksForPagesUntilThereAreNone() {
            PageFormat format = new PageFormat();
            Paper paper = new Paper();
            paper.setImageableArea(72, 72, 400, 160); // diez líneas por página
            format.setPaper(paper);
            Receipt receipt = new Receipt(Collections.nCopies(25, "Café 120.00"));
            Graphics g = new BufferedImage(600, 800, BufferedImage.TYPE_INT_RGB).getGraphics();
            assertThat(receipt.print(g, format, 0)).isEqualTo(Printable.PAGE_EXISTS);
            assertThat(receipt.print(g, format, 0)).isEqualTo(Printable.PAGE_EXISTS); // puede repetirla
            assertThat(receipt.print(g, format, 2)).isEqualTo(Printable.PAGE_EXISTS);
            assertThat(receipt.print(g, format, 3)).isEqualTo(Printable.NO_SUCH_PAGE);
        }
    }

    @Nested
    class Desktop {

        @Test
        void theClipboardOffersFlavors() throws Exception {
            Clipboard clipboard = new Clipboard("privado"); // el del sistema es del usuario: no se toca en pruebas
            StringSelection copied = new StringSelection("CAF-0001");
            boolean[] lost = new boolean[1];
            clipboard.setContents(copied, (board, contents) -> lost[0] = true);
            assertThat(clipboard.getData(DataFlavor.stringFlavor)).isEqualTo("CAF-0001");
            assertThatThrownBy(() -> clipboard.getData(DataFlavor.imageFlavor))
                    .isInstanceOf(UnsupportedFlavorException.class);
            clipboard.setContents(new StringSelection("otro"), null);
            EventQueue.invokeAndWait(() -> { });
            assertThat(lost[0]).isTrue(); // quien copió antes se entera de que ya no es el dueño
        }

        @Test
        void withoutAScreenTheNativeToolkitRefuses() {
            assertThatThrownBy(() -> new Button("Cargar")).isInstanceOf(HeadlessException.class);
            assertThatThrownBy(Robot::new).isInstanceOf(java.awt.AWTException.class);
            assertThatThrownBy(() -> Toolkit.getDefaultToolkit().getScreenSize()).isInstanceOf(HeadlessException.class);
            assertThat(java.awt.Desktop.isDesktopSupported()).isFalse(); // siempre se pregunta antes
            assertThat(java.awt.SystemTray.isSupported()).isFalse();
        }

        @Test
        @SuppressWarnings("removal")
        void appletsAreStillThereButMarkedForRemoval() {
            Deprecated mark = java.applet.Applet.class.getAnnotation(Deprecated.class);
            assertThat(mark.since()).isEqualTo("9");
            assertThat(mark.forRemoval()).isTrue(); // desde [17]
        }
    }
}
