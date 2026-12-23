package dev.raul.oskar.learning.java.logging.jul;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class JulTest {

    private static Logger fresh(String name) {
        Logger logger = Logger.getLogger(name);
        logger.setUseParentHandlers(false); // aislado de la consola del logger raíz
        return logger;
    }

    @Test
    void levelsAreInheritedThroughTheDottedHierarchy() {
        Logger shop = fresh("jt1.tienda");
        Logger orders = Logger.getLogger("jt1.tienda.pedidos");
        shop.setLevel(Level.WARNING);
        assertThat(orders.getParent()).isSameAs(shop);       // la jerarquía sale de los puntos del nombre
        assertThat(orders.getLevel()).isNull();              // sin nivel propio…
        assertThat(orders.isLoggable(Level.INFO)).isFalse(); // …hereda WARNING del padre
        orders.setLevel(Level.FINE);
        assertThat(orders.isLoggable(Level.FINE)).isTrue();
    }

    @Test
    void additivitySendsEachRecordToTheParentHandlersToo() {
        Logger shop = fresh("jt2.tienda");
        Logger orders = Logger.getLogger("jt2.tienda.pedidos");
        JulLab.Capture parent = JulLab.capture(shop);
        JulLab.Capture child = JulLab.capture(orders);
        orders.info("pedido 1");
        assertThat(child.records).hasSize(1);
        assertThat(parent.records).hasSize(1); // también subió al padre: el origen de los logs duplicados
        orders.setUseParentHandlers(false);    // la "additividad" de JUL
        orders.info("pedido 2");
        assertThat(parent.records).hasSize(1);
    }

    @Test
    void aSupplierIsNotEvaluatedWhenTheLevelIsOff() {
        Logger logger = fresh("jt3.costo");
        logger.setLevel(Level.INFO);
        AtomicInteger built = new AtomicInteger();
        logger.fine("total: " + expensive(built));       // la concatenación se evalúa aunque FINE esté apagado
        logger.fine(() -> "total: " + expensive(built)); // el Supplier no
        assertThat(built).hasValue(1);
    }

    private static String expensive(AtomicInteger counter) {
        counter.incrementAndGet();
        return "un cálculo caro";
    }

    @Test
    void locationInformationIsInferredByWalkingTheStack() {
        Logger logger = fresh("jt4.ubicacion");
        JulLab.Capture capture = JulLab.capture(logger);
        logger.warning("sin stock");
        LogRecord record = capture.records.getFirst();
        assertThat(record.getSourceClassName()).isEqualTo(JulTest.class.getName()); // nadie se lo pasó: se calculó
        assertThat(record.getSourceMethodName()).isEqualTo("locationInformationIsInferredByWalkingTheStack");
        assertThat(new JulLab.OneLine().format(record))
                .isEqualTo("WARNING [jt4.ubicacion] JulTest.locationInformationIsInferredByWalkingTheStack - sin stock%n".formatted());
    }

    @Test
    void parametersUseMessageFormatSyntax() {
        Logger logger = fresh("jt5.formato");
        JulLab.Capture capture = JulLab.capture(logger);
        logger.log(Level.INFO, "pedido {0} de {1}", new Object[] {42, "ana"});
        assertThat(new JulLab.OneLine().formatMessage(capture.records.getFirst())).isEqualTo("pedido 42 de ana"); // {0}, no {}
    }

    @Test
    void systemLoggerRoutesToJulByDefault() {
        Logger logger = fresh("jt6.sistema");
        JulLab.Capture capture = JulLab.capture(logger);
        System.getLogger("jt6.sistema").log(System.Logger.Level.WARNING, "desde System.Logger");
        assertThat(capture.records).extracting(LogRecord::getMessage).containsExactly("desde System.Logger");
        assertThat(capture.records.getFirst().getLevel()).isEqualTo(Level.WARNING);
    }
}
