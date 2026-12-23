package dev.raul.oskar.learning.java.servlets;

import jakarta.servlet.AsyncContext;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;

/**
 * Los servlets de la tienda. Un servlet es <em>una instancia compartida</em> por todos los hilos que atienden
 * peticiones: un campo mutable en un servlet es estado compartido entre peticiones concurrentes.
 */
public final class ShopServlets {

    private ShopServlets() {
    }

    /** Registra las llamadas a su ciclo de vida: {@code init} una vez, {@code service} por petición, {@code destroy} al final. */
    public static final class LifecycleServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;
        public static final List<String> EVENTS = new CopyOnWriteArrayList<>();

        @Override
        public void init(ServletConfig config) throws ServletException {
            super.init(config);
            EVENTS.add("init " + config.getInitParameter("tienda"));
        }

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            EVENTS.add("service " + Thread.currentThread().getName().startsWith("http-nio"));
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().print("ok");
        }

        @Override
        public void destroy() {
            EVENTS.add("destroy");
        }
    }

    /** El error clásico: un contador en un campo del servlet, incrementado por peticiones concurrentes. */
    public static final class VisitsServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;
        private int unsafeVisits;                                       // estado compartido sin protección
        private final AtomicInteger safeVisits = new AtomicInteger();

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            if (req.getParameter("leer") != null) {
                resp.getWriter().print(unsafeVisits + "," + safeVisits.get());
                return;
            }
            int read = unsafeVisits;
            LockSupport.parkNanos(200_000); // ensancha la ventana entre leer y escribir
            unsafeVisits = read + 1;
            safeVisits.incrementAndGet();
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        }
    }

    /** Carrito en la sesión: el contenedor manda una cookie {@code JSESSIONID} y guarda el estado de este usuario. */
    public static final class CartServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            HttpSession session = req.getSession(); // la crea si no existe
            @SuppressWarnings("unchecked")
            List<String> cart = (List<String>) session.getAttribute("cart");
            if (cart == null) {
                cart = new ArrayList<>();
            }
            cart.add(req.getParameter("sku"));
            session.setAttribute("cart", cart); // volver a ponerlo: con sesiones replicadas, así se marca como cambiado
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().print(cart);
        }
    }

    /** {@code forward} entrega la petición a otro recurso (el original no escribe nada); {@code include} lo incrusta. */
    public static final class DispatchServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
            resp.setContentType("text/plain;charset=UTF-8");
            if ("forward".equals(req.getParameter("modo"))) {
                req.getRequestDispatcher("/fragmento").forward(req, resp);
            } else {
                resp.getWriter().print("[antes]");
                req.getRequestDispatcher("/fragmento").include(req, resp);
                resp.getWriter().print("[después]");
            }
        }
    }

    public static final class FragmentServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.getWriter().print("{fragmento}");
        }
    }

    /**
     * Servlet asíncrono [3.0]: libera el hilo del contenedor mientras espera (aquí, una pasarela lenta en otro pool) y
     * responde cuando llega el resultado. Con hilos virtuales en el contenedor, el modelo bloqueante vuelve a bastar.
     */
    public static final class AsyncQuoteServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;
        private static final ExecutorService GATEWAY = Executors.newVirtualThreadPerTaskExecutor();

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
            String containerThread = Thread.currentThread().getName();
            AsyncContext async = req.startAsync();
            GATEWAY.execute(() -> {
                try {
                    Thread.sleep(100);
                    async.getResponse().setContentType("text/plain;charset=UTF-8");
                    async.getResponse().getWriter().print("cotización lista; la pidió " + containerThread);
                } catch (InterruptedException | IOException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    async.complete();
                }
            });
        }
    }

    /** Un servlet que falla, para ver la página de error configurada. */
    public static final class FailingServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
            throw new IllegalStateException("inventario no disponible");
        }
    }

    /** La página de error: el contenedor la llama con atributos que describen el error. */
    public static final class ErrorPageServlet extends HttpServlet {
        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            Throwable error = (Throwable) req.getAttribute("jakarta.servlet.error.exception");
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().print("Lo sentimos: " + (error == null ? "error" : error.getMessage()));
        }
    }
}
