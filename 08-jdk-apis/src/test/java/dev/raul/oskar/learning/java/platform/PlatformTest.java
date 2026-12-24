package dev.raul.oskar.learning.java.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.PlatformLoggingMXBean;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.random.RandomGenerator;
import java.util.random.RandomGenerator.SplittableGenerator;
import java.util.random.RandomGeneratorFactory;
import java.util.stream.LongStream;
import java.util.zip.CRC32;
import java.util.zip.CRC32C;
import java.util.zip.Checksum;
import javax.management.Attribute;
import javax.management.InstanceAlreadyExistsException;
import javax.management.JMX;
import javax.management.MBeanServer;
import javax.management.MBeanServerConnection;
import javax.management.MBeanServerFactory;
import javax.management.NotCompliantMBeanException;
import javax.management.Notification;
import javax.management.ObjectName;
import javax.management.RuntimeMBeanException;
import javax.management.openmbean.CompositeData;
import javax.management.remote.JMXConnector;
import javax.naming.InitialContext;
import javax.naming.NoInitialContextException;
import javax.script.ScriptEngineManager;
import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetMetaDataImpl;
import javax.sql.rowset.RowSetProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PlatformTest {

    @Nested
    class Jmx {

        private final MBeanServer beans = MBeanServerFactory.newMBeanServer(); // uno propio: nada global que limpiar
        private final ShopMonitor shop = new ShopMonitor(10);
        private ObjectName name;

        @BeforeEach
        void register() throws Exception {
            name = new ObjectName("dev.raul.oskar:type=ShopMonitor,name=centro");
            beans.registerMBean(shop, name);
        }

        @Test
        void gettersAreAttributesAndMethodsAreOperations() throws Exception {
            shop.place("CAF-0001", 1);
            assertThat(beans.getAttribute(name, "MaxPending")).isEqualTo(10);
            beans.setAttribute(name, new Attribute("MaxPending", 3)); // cambia la app en marcha
            assertThat(shop.place("CAF-0001", 5)).isFalse();
            assertThat(beans.invoke(name, "clearCache", null, null)).isEqualTo(1);
            assertThat(shop.getCache()).isEmpty();
        }

        @Test
        void anMxBeanTravelsAsStandardTypes() throws Exception {
            shop.place("CAF-0001", 1);
            CompositeData totals = (CompositeData) beans.getAttribute(name, "Totals"); // no nuestro record
            assertThat(totals.get("orders")).isEqualTo(1L);
            ShopMonitorMXBean proxy = JMX.newMXBeanProxy(beans, name, ShopMonitorMXBean.class);
            assertThat(proxy.getTotals()).isEqualTo(new ShopMonitorMXBean.Totals(1, 0)); // el proxy lo reconstruye
        }

        @Test
        void aBadValueIsRejectedByTheBean() {
            assertThatThrownBy(() -> beans.setAttribute(name, new Attribute("MaxPending", -1)))
                    .isInstanceOf(RuntimeMBeanException.class)
                    .hasCauseInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void namesAreUniqueAndCanBeQueried() throws Exception {
            assertThatThrownBy(() -> beans.registerMBean(new ShopMonitor(1), name))
                    .isInstanceOf(InstanceAlreadyExistsException.class); // típico al recargar una app sin desregistrar
            beans.registerMBean(new ShopMonitor(1), new ObjectName("dev.raul.oskar:type=ShopMonitor,name=norte"));
            assertThat(beans.queryNames(new ObjectName("dev.raul.oskar:type=ShopMonitor,*"), null)).hasSize(2);
            assertThatThrownBy(() -> beans.registerMBean("un texto", new ObjectName("dev.raul.oskar:type=Texto")))
                    .isInstanceOf(NotCompliantMBeanException.class);
        }

        @Test
        void aRemoteClientReadsActsAndListens() throws Exception {
            shop.place("CAF-0001", 1);
            BlockingQueue<Notification> alerts = new LinkedBlockingQueue<>();
            try (JmxLink link = new JmxLink(beans, "operador", "cambiame");
                    JMXConnector connector = JmxLink.connect(link.url(), "operador", "cambiame")) {
                MBeanServerConnection remote = connector.getMBeanServerConnection();
                remote.addNotificationListener(name, (alert, handback) -> alerts.add(alert), null, null);
                ShopMonitorMXBean proxy = JMX.newMXBeanProxy(remote, name, ShopMonitorMXBean.class);
                assertThat(proxy.getCache()).containsExactly(Map.entry("CAF-0001", 1));

                proxy.setMaxPending(0);
                shop.place("TAZ-0001", 1);
                Notification alert = alerts.poll(10, TimeUnit.SECONDS);
                assertThat(alert).isNotNull();
                assertThat(alert.getMessage()).isEqualTo("TAZ-0001 rechazado: 1 pendientes");
            }
        }

        @Test
        void aRemoteClientNeedsThePassword() throws Exception {
            try (JmxLink link = new JmxLink(beans, "operador", "cambiame")) {
                assertThatThrownBy(() -> JmxLink.connect(link.url(), "operador", "mala"))
                        .isInstanceOf(SecurityException.class);
            }
        }

        @Test
        void theJvmPublishesItsOwnBeans() {
            MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
            assertThat(memory.getHeapMemoryUsage().getUsed()).isPositive();
            Logger logger = Logger.getLogger("platform.lesson");
            ManagementFactory.getPlatformMXBean(PlatformLoggingMXBean.class).setLoggerLevel("platform.lesson", "FINE");
            assertThat(logger.isLoggable(java.util.logging.Level.FINE)).isTrue(); // nivel de log sin reiniciar
        }
    }

    @Nested
    class Processes {

        private static final Duration LONG = Duration.ofSeconds(30);

        @Test
        void argumentsAreNotInterpretedByAShell() throws Exception {
            assertThat(Commands.run(LONG, List.of("echo", "a  b; echo $HOME *")).output()).isEqualTo("a  b; echo $HOME *\n");
        }

        @Test
        @SuppressWarnings("deprecation") // exec(String), deprecado en [18]
        void runtimeExecSplitsAtEverySpace() throws Exception {
            Process process = Runtime.getRuntime().exec("echo 'dos palabras'");
            // Las comillas no agrupan: son dos argumentos, con una comilla suelta cada uno
            assertThat(new String(process.getInputStream().readAllBytes())).isEqualTo("'dos palabras'\n");
        }

        @Test
        void aProcessNobodyReadsGetsStuck() throws Exception {
            List<String> chatty = List.of("sh", "-c", "head -c 1000000 /dev/zero | tr '\\0' x");
            Process stuck = new ProcessBuilder(chatty).start();
            assertThat(stuck.waitFor(500, TimeUnit.MILLISECONDS)).isFalse(); // espera sin leer: tubería llena
            Commands.killTree(stuck.toHandle());

            Commands.Result result = Commands.run(LONG, chatty);
            assertThat(result.exitCode()).isZero();
            assertThat(result.output()).hasSize(1_000_000);
        }

        @Test
        void aTimeoutKillsTheWholeFamily() throws Exception {
            long start = System.nanoTime();
            Commands.Result result = Commands.run(Duration.ofMillis(500), List.of("sh", "-c", "sleep 30 & echo $!; wait"));
            assertThat(result.timedOut()).isTrue();
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(20));
            long grandchild = Long.parseLong(result.output().strip());
            ProcessHandle.of(grandchild).ifPresent(handle -> handle.onExit().join());
            assertThat(ProcessHandle.of(grandchild).filter(ProcessHandle::isAlive)).isEmpty();
        }

        @Test
        void aProcessKnowsItsRelatives() throws Exception {
            Process child = new ProcessBuilder("sleep", "30").start();
            assertThat(child.toHandle().parent()).contains(ProcessHandle.current());
            var exit = child.onExit(); // CompletableFuture: se entera sin un hilo esperando
            child.destroy();
            assertThat(exit.get(10, TimeUnit.SECONDS).exitValue()).isEqualTo(128 + 15); // SIGTERM
        }
    }

    @Nested
    class RandomNumbers {

        @Test
        void oneInterfaceManyAlgorithms() {
            assertThat(RandomGeneratorFactory.all().map(RandomGeneratorFactory::name))
                    .contains("Random", "SplittableRandom", "SecureRandom", "L64X128MixRandom", "Xoshiro256PlusPlus");
            RandomGenerator legacy = new Random(42); // las clases de siempre también la implementan
            assertThat(legacy.nextInt(10, 20)).isBetween(10, 19); // con mínimo y máximo, desde [17]
        }

        @Test
        void aSeedMakesItReproducible() {
            RandomGeneratorFactory<RandomGenerator> factory = RandomGeneratorFactory.of("L64X128MixRandom");
            assertThat(factory.create(42).nextLong()).isEqualTo(factory.create(42).nextLong());
            assertThatThrownBy(() -> ThreadLocalRandom.current().setSeed(42)) // es de todos: no se le pone semilla
                    .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void splitGivesEachTaskItsOwnGenerator() {
            long first = simulate(4);
            assertThat(simulate(4)).isEqualTo(first); // el mismo resultado aunque los hilos corran en otro orden
        }

        private static long simulate(int tasks) {
            SplittableGenerator root = (SplittableGenerator) RandomGeneratorFactory.of("L64X128MixRandom").create(7);
            List<SplittableGenerator> generators = root.splits(tasks).toList(); // se reparten antes de ir en paralelo
            return generators.parallelStream().mapToLong(g -> LongStream.range(0, 1_000).map(i -> g.nextInt(100)).sum()).sum();
        }
    }

    @Nested
    class Corners {

        @Test
        void everyStandardModuleHasAPlaceInTheCourse() {
            assertThat(JdkModules.visits().keySet()).containsExactlyInAnyOrderElementsOf(JdkModules.standard());
        }

        @Test
        void theModulesOfJava11AreGone() {
            assertThat(JdkModules.standard()).doesNotContainAnyElementsOf(JdkModules.REMOVED.keySet());
            for (String type : List.of("javax.xml.bind.JAXBContext", "javax.annotation.PostConstruct",
                    "javax.activation.DataSource")) {
                assertThatThrownBy(() -> Class.forName(type)).isInstanceOf(ClassNotFoundException.class);
            }
        }

        @Test
        void thereIsNoJavaScriptEngine() {
            assertThat(new ScriptEngineManager().getEngineByName("javascript")).isNull(); // Nashorn, removido en [15]
        }

        @Test
        void jndiIsAnApiWithoutAnImplementation() {
            assertThatThrownBy(() -> new InitialContext().lookup("java:comp/env/jdbc/tienda"))
                    .isInstanceOf(NoInitialContextException.class); // la pone el servidor de aplicaciones
            assertThatThrownBy(() -> DriverManager.getConnection("jdbc:nada:tienda"))
                    .isInstanceOf(SQLException.class).hasMessageContaining("No suitable driver"); // como JDBC
        }

        @Test
        void rmiCopiesItsArguments() throws Exception {
            try (RemotePrices.Server server = new RemotePrices.Server(Map.of("CAF-0001", "120.00"))) {
                RemotePrices stub = server.export();
                assertThat(stub.price("CAF-0001")).isEqualTo("120.00");
                List<String> skus = new ArrayList<>(List.of("CAF-0001", "TAZ-0001"));
                assertThat(stub.drain(skus)).isEqualTo(2);
                assertThat(skus).hasSize(2); // se vació la copia que viajó
                assertThat(server.drain(skus)).isEqualTo(2);
                assertThat(skus).isEmpty(); // en local, el mismo objeto
            }
        }

        @Test
        void aCachedRowSetWorksWithoutAConnection() throws Exception {
            try (CachedRowSet rows = RowSetProvider.newFactory().createCachedRowSet()) {
                RowSetMetaDataImpl columns = new RowSetMetaDataImpl();
                columns.setColumnCount(1);
                columns.setColumnName(1, "sku");
                columns.setColumnType(1, Types.VARCHAR);
                rows.setMetaData(columns);
                rows.moveToInsertRow();
                rows.updateString("sku", "CAF-0001");
                rows.insertRow();
                rows.moveToCurrentRow();
                rows.beforeFirst();
                assertThat(rows.next()).isTrue();
                assertThat(rows.getString("sku")).isEqualTo("CAF-0001");
            }
        }

        @Test
        void crc32cIsAnotherPolynomial() {
            byte[] check = "123456789".getBytes(); // el vector de prueba clásico de los CRC
            assertThat(checksum(new CRC32(), check)).isEqualTo(0xCBF43926L);
            assertThat(checksum(new CRC32C(), check)).isEqualTo(0xE3069283L);
        }

        private static long checksum(Checksum checksum, byte[] data) {
            checksum.update(data);
            return checksum.getValue();
        }
    }
}
