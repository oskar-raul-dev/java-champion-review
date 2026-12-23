package dev.raul.oskar.learning.java.logging.logback;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.AsyncAppender;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.read.ListAppender;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.KeyValuePair;

class LogbackTest {

    @Test
    void parameterizedMessagesAndTheFluentApi() {
        ListAppender<ILoggingEvent> list = Logs.list("lt1");
        Logs.logger("lt1").addAppender(list);
        Logger log = LoggerFactory.getLogger("lt1");
        log.info("pedido {} de {}", 42, "ana");
        log.atWarn().setMessage("stock bajo de {}").addArgument("CAF-0001").addKeyValue("unidades", 2).log();
        assertThat(list.list).extracting(ILoggingEvent::getFormattedMessage)
                .containsExactly("pedido 42 de ana", "stock bajo de CAF-0001");
        assertThat(list.list.get(1).getKeyValuePairs()).extracting((KeyValuePair kv) -> kv.key + "=" + kv.value)
                .containsExactly("unidades=2"); // pares clave-valor de SLF4J 2: logging estructurado
    }

    @Test
    void additivityDuplicatesThroughInheritedAppenders() {
        ListAppender<ILoggingEvent> parent = Logs.list("lt2-padre");
        ListAppender<ILoggingEvent> child = Logs.list("lt2-hijo");
        Logs.logger("lt2").addAppender(parent);
        Logs.logger("lt2.pedidos").addAppender(child);
        LoggerFactory.getLogger("lt2.pedidos").info("uno");
        assertThat(parent.list).hasSize(1);
        assertThat(child.list).hasSize(1);
        Logs.logger("lt2.pedidos").setAdditive(false);
        LoggerFactory.getLogger("lt2.pedidos").info("dos");
        assertThat(parent.list).hasSize(1); // ya no sube
    }

    @Test
    void levelsChangeAtRuntime() {
        Logger log = LoggerFactory.getLogger("lt3");
        Logs.logger("lt3").setLevel(Level.WARN);
        assertThat(log.isInfoEnabled()).isFalse();
        Logs.logger("lt3").setLevel(Level.DEBUG); // lo que hace un endpoint de administración o JMX
        assertThat(log.isDebugEnabled()).isTrue();
    }

    @Test
    void aPatternTurnsEventsIntoLines() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        var appender = Logs.pattern("%-5level [%X{correlationId}] %logger{0} - %msg%n", out);
        Logs.logger("lt4.tienda.Pagos").addAppender(appender);
        MDC.put("correlationId", "req-7");
        try {
            LoggerFactory.getLogger("lt4.tienda.Pagos").warn("tarjeta rechazada");
        } finally {
            MDC.remove("correlationId");
        }
        assertThat(out.toString(StandardCharsets.UTF_8)).isEqualTo("WARN  [req-7] Pagos - tarjeta rechazada%n".formatted());
    }

    @Test
    void theMdcDoesNotCrossToAPoolUnlessTheExecutorCarriesIt() throws Exception {
        ListAppender<ILoggingEvent> list = Logs.list("lt5");
        Logs.logger("lt5").addAppender(list);
        Logger log = LoggerFactory.getLogger("lt5");
        try (ExecutorService pool = Executors.newFixedThreadPool(1)) {
            MDC.put("correlationId", "req-9");
            try {
                pool.submit(() -> log.info("sin decorar")).get();
                CountDownLatch done = new CountDownLatch(1);
                Logs.withMdc(pool).execute(() -> {
                    log.info("decorado");
                    done.countDown();
                });
                assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
            } finally {
                MDC.clear();
            }
        }
        assertThat(list.list.get(0).getMDCPropertyMap()).doesNotContainKey("correlationId"); // se perdió
        assertThat(list.list.get(1).getMDCPropertyMap()).containsEntry("correlationId", "req-9");
    }

    @Test
    void anAsyncAppenderDropsLowLevelEventsWhenItsQueueFills() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        List<String> written = new CopyOnWriteArrayList<>();
        AppenderBase<ILoggingEvent> slow = new AppenderBase<>() {
            @Override
            protected void append(ILoggingEvent event) {
                try {
                    release.await(); // un disco lento: el hilo del appender se queda aquí
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                written.add(event.getFormattedMessage());
            }
        };
        slow.setContext(Logs.context());
        slow.start();
        AsyncAppender async = new AsyncAppender();
        async.setContext(Logs.context());
        async.setQueueSize(10);
        async.setDiscardingThreshold(5); // con 5 o menos lugares libres, se tiran TRACE, DEBUG e INFO
        async.setNeverBlock(true);       // y si se llena del todo, se tira también lo demás en lugar de bloquear
        async.addAppender(slow);
        async.start();
        Logs.logger("lt6").addAppender(async);
        Logs.logger("lt6").setAdditive(false);
        Logger log = LoggerFactory.getLogger("lt6");
        for (int i = 0; i < 30; i++) {
            log.info("info {}", i);
        }
        log.error("un error");
        release.countDown();
        async.stop(); // vacía la cola
        // cuántos INFO entran depende de cuándo vacía la cola el hilo del appender; que se pierden, no
        assertThat(written).contains("un error");
        assertThat(written.stream().filter(m -> m.startsWith("info"))).hasSizeLessThan(30);
    }
}
