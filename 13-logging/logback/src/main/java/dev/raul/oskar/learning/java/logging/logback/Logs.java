package dev.raul.oskar.learning.java.logging.logback;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.read.ListAppender;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.concurrent.Executor;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Logback, el backend nativo de SLF4J, configurado por código (lo normal es {@code logback.xml}): appenders, un
 * patrón, la additividad y el MDC. El código de la app solo ve la fachada SLF4J; esto es lo que hay detrás.
 */
public final class Logs {

    private Logs() {
    }

    public static LoggerContext context() {
        return (LoggerContext) LoggerFactory.getILoggerFactory();
    }

    /** El logger de Logback detrás de un nombre (para configurarlo: nivel, appenders, additividad). */
    public static Logger logger(String name) {
        return context().getLogger(name);
    }

    /**
     * Un appender que guarda los eventos en memoria. Logback lee el MDC, el nombre del hilo y los argumentos <em>de
     * forma perezosa</em>: un evento guardado para después hay que "prepararlo" mientras sigue en el hilo que registró
     * (lo mismo hace {@code AsyncAppender} antes de encolar), o su MDC saldrá vacío.
     */
    public static ListAppender<ILoggingEvent> list(String name) {
        ListAppender<ILoggingEvent> appender = new ListAppender<>() {
            @Override
            protected void append(ILoggingEvent event) {
                event.prepareForDeferredProcessing();
                super.append(event);
            }
        };
        appender.setName(name);
        appender.setContext(context());
        appender.start();
        return appender;
    }

    /** Un appender que escribe con un patrón en un búfer: lo que vería la consola o un archivo. */
    public static OutputStreamAppender<ILoggingEvent> pattern(String pattern, ByteArrayOutputStream out) {
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context());
        encoder.setPattern(pattern);
        encoder.start();
        OutputStreamAppender<ILoggingEvent> appender = new OutputStreamAppender<>();
        appender.setContext(context());
        appender.setEncoder(encoder);
        appender.setOutputStream(out);
        appender.start();
        return appender;
    }

    /**
     * Decora un executor para que cada tarea corra con el MDC de quien la envió: el MDC vive en un {@code ThreadLocal}
     * y no cruza solo a otro hilo.
     */
    public static Executor withMdc(Executor delegate) {
        return task -> {
            Map<String, String> captured = MDC.getCopyOfContextMap();
            delegate.execute(() -> {
                Map<String, String> previous = MDC.getCopyOfContextMap();
                if (captured != null) {
                    MDC.setContextMap(captured);
                } else {
                    MDC.clear();
                }
                try {
                    task.run();
                } finally {
                    if (previous != null) {
                        MDC.setContextMap(previous);
                    } else {
                        MDC.clear();
                    }
                }
            });
        };
    }
}
