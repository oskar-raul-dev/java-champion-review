package dev.raul.oskar.learning.java.concurrency25;

import java.util.NoSuchElementException;
import java.util.concurrent.Callable;

/**
 * Scoped Values [25] (JEP 506, final): el reemplazo de {@code ThreadLocal} pensado para hilos virtuales. Un valor se
 * <em>liga</em> para la ejecución de un bloque ({@code ScopedValue.where(KEY, v).run(...)}) y deja de existir al salir:
 * no hay {@code set}, no hay {@code remove} que olvidar, y los hilos hijos de un {@code StructuredTaskScope} lo heredan
 * sin copiarlo. Con un {@code ThreadLocal}, cada uno de cien mil hilos virtuales tendría su copia mutable, y un
 * {@code remove} olvidado en un pool deja el valor de una petición visible para la siguiente.
 */
public final class RequestContext {

    /** El id de la petición en curso: lo que antes iba en un {@code ThreadLocal} o en el MDC del logger. */
    public static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();
    public static final ScopedValue<String> CUSTOMER = ScopedValue.newInstance();

    private RequestContext() {
    }

    /** Atiende una petición con su contexto ligado; al volver, el valor ya no existe. */
    public static <T> T handle(String requestId, String customer, Callable<T> work) throws Exception {
        return ScopedValue.where(REQUEST_ID, requestId).where(CUSTOMER, customer).call(work::call);
    }

    /** Lo que haría un logger: leer el contexto sin recibirlo como parámetro. */
    public static String logLine(String message) {
        return "[" + REQUEST_ID.orElse("sin-petición") + "] " + message;
    }

    /** {@code get()} fuera de un bloque que lo ligó lanza: no hay valor "por defecto" escondido. */
    public static String currentRequestOrThrow() {
        try {
            return REQUEST_ID.get();
        } catch (NoSuchElementException e) {
            return "no ligado";
        }
    }

    /** Re-ligar dentro de un bloque: el valor nuevo vale solo adentro; afuera vuelve el anterior. */
    public static String nested() throws Exception {
        return ScopedValue.where(REQUEST_ID, "externa").call(() -> {
            String inner = ScopedValue.where(REQUEST_ID, "interna").call(REQUEST_ID::get);
            return inner + "/" + REQUEST_ID.get();
        });
    }
}
