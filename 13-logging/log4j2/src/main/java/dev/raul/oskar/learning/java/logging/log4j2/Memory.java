package dev.raul.oskar.learning.java.logging.log4j2;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.layout.PatternLayout;

/**
 * Un appender de Log4j 2 que guarda las líneas ya formateadas en memoria, y la forma de conectarlo por código a un
 * logger (lo normal es {@code log4j2.xml}).
 */
public final class Memory extends AbstractAppender {

    public final List<String> lines = new CopyOnWriteArrayList<>();

    private Memory(String name, Layout<? extends Serializable> layout) {
        super(name, null, layout, true, Property.EMPTY_ARRAY);
    }

    @Override
    public void append(LogEvent event) {
        lines.add(new String(getLayout().toByteArray(event), java.nio.charset.StandardCharsets.UTF_8).strip());
    }

    /** Conecta un appender nuevo con {@code pattern} a {@code loggerName}, sin additividad. */
    public static Memory attach(String loggerName, String pattern) {
        LoggerContext context = (LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        Configuration config = context.getConfiguration();
        PatternLayout layout = PatternLayout.newBuilder().setConfiguration(config).setPattern(pattern).build();
        Memory appender = new Memory("memoria-" + loggerName, layout);
        appender.start();
        config.addAppender(appender);
        LoggerConfig logger = new LoggerConfig(loggerName, org.apache.logging.log4j.Level.ALL, false);
        logger.addAppender(appender, null, null);
        config.addLogger(loggerName, logger);
        context.updateLoggers();
        return appender;
    }
}
