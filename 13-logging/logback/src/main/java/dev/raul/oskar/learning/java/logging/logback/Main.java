package dev.raul.oskar.learning.java.logging.logback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/** Recorrido del módulo {@code logback}: la fachada SLF4J con Logback detrás y un correlation id en el MDC. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        MDC.put("correlationId", "req-42");
        try {
            LOG.info("pedido {} confirmado por {} MXN", 42, "325.00");
            LOG.atWarn().setMessage("stock bajo de {}").addArgument("CAF-0001").addKeyValue("unidades", 2).log();
        } finally {
            MDC.clear();
        }
    }
}
