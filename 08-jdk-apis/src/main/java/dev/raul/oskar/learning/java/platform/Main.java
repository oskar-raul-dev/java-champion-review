package dev.raul.oskar.learning.java.platform;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.util.List;
import java.util.random.RandomGenerator;
import javax.management.JMX;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import javax.management.remote.JMXConnector;

/** Recorrido de la lección {@code platform}: módulos, procesos, azar reproducible y una consola JMX. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println(JdkModules.standard().size() + " módulos java.*: " + JdkModules.standard());

        String java = ProcessHandle.current().info().command().orElse("java");
        System.out.println("Esta JVM: pid " + ProcessHandle.current().pid());
        System.out.println(Commands.run(Duration.ofSeconds(20), List.of(java, "--version")).output().lines().findFirst());

        System.out.println("Generadores: "
                + RandomGenerator.of("L64X128MixRandom").getClass().getSimpleName() + " · "
                + RandomGenerator.getDefault().getClass().getSimpleName());

        MBeanServer beans = ManagementFactory.getPlatformMBeanServer();
        ObjectName name = new ObjectName("dev.raul.oskar:type=ShopMonitor");
        ShopMonitor shop = new ShopMonitor(10);
        beans.registerMBean(shop, name);
        shop.place("CAF-0001", 1);
        try (JmxLink link = new JmxLink(beans, "operador", "cambiame");
                JMXConnector connector = JmxLink.connect(link.url(), "operador", "cambiame")) {
            ShopMonitorMXBean remote = JMX.newMXBeanProxy(connector.getMBeanServerConnection(), name, ShopMonitorMXBean.class);
            System.out.println("Por JMX: " + remote.getTotals() + ", caché " + remote.getCache());
            System.out.println("Borrados de la caché: " + remote.clearCache() + " → " + shop.getCache());
        } finally {
            beans.unregisterMBean(name);
        }
    }
}
