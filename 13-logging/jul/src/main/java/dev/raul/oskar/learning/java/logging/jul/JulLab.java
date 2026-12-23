package dev.raul.oskar.learning.java.logging.jul;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * {@code java.util.logging} (JUL, [1.4]), el logging que trae el JDK: loggers con nombre en jerarquía (por puntos),
 * niveles heredados, {@code Handler}s que publican y {@code Formatter}s que dan formato. Todo lo que luego copiaron
 * (o mejoraron) Log4j, Logback y compañía está aquí.
 */
public final class JulLab {

    private JulLab() {
    }

    /** Un handler que guarda los registros en una lista, para mirarlos en las pruebas. */
    public static final class Capture extends Handler {
        public final List<LogRecord> records = new ArrayList<>();

        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                // la clase y el método se infieren recorriendo la pila la primera vez que alguien los pide: tiene que
                // ser aquí, todavía dentro de la llamada al logger. Después, la pila ya no tiene al llamador
                record.getSourceClassName();
                records.add(record);
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    /** Un formato de una línea, como el {@code %d %-5level [%thread] %logger - %msg} de Logback. */
    public static final class OneLine extends Formatter {
        @Override
        public String format(LogRecord r) {
            return String.format("%-7s [%s] %s.%s - %s%n", r.getLevel(), r.getLoggerName(),
                    r.getSourceClassName().substring(r.getSourceClassName().lastIndexOf('.') + 1),
                    r.getSourceMethodName(), formatMessage(r));
        }
    }

    /** Un logger aislado de la configuración global (sin handlers del padre raíz) con un handler de captura. */
    public static Capture capture(Logger logger) {
        Capture capture = new Capture();
        capture.setLevel(Level.ALL);
        logger.addHandler(capture);
        return capture;
    }
}
