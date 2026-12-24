package dev.raul.oskar.learning.java.platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import javax.management.MBeanNotificationInfo;
import javax.management.Notification;
import javax.management.NotificationBroadcasterSupport;

/** El MBean: la app lo usa como un objeto normal y JMX lo muestra desde otros hilos, así que todo es thread-safe. */
public final class ShopMonitor extends NotificationBroadcasterSupport implements ShopMonitorMXBean {

    public static final String REJECTED = "shop.order.rejected";

    private final Map<String, Integer> cache = new ConcurrentHashMap<>();
    private final AtomicLong orders = new AtomicLong();
    private final AtomicLong rejected = new AtomicLong();
    private volatile int maxPending;

    public ShopMonitor(int maxPending) {
        super(new MBeanNotificationInfo(new String[] {REJECTED}, Notification.class.getName(), "Pedido rechazado"));
        this.maxPending = maxPending;
    }

    /** Un pedido llega; si hay demasiados pendientes se rechaza y se avisa a quien esté escuchando. */
    public boolean place(String sku, int pending) {
        if (pending > maxPending) {
            sendNotification(new Notification(REJECTED, this, rejected.incrementAndGet(),
                    sku + " rechazado: " + pending + " pendientes"));
            return false;
        }
        cache.merge(sku, 1, Integer::sum);
        orders.incrementAndGet();
        return true;
    }

    @Override
    public Totals getTotals() {
        return new Totals(orders.get(), rejected.get());
    }

    @Override
    public Map<String, Integer> getCache() {
        return Map.copyOf(cache);
    }

    @Override
    public int getMaxPending() {
        return maxPending;
    }

    @Override
    public void setMaxPending(int maxPending) {
        if (maxPending < 0) {
            throw new IllegalArgumentException("Negativo: " + maxPending); // lo que llega por JMX también se valida
        }
        this.maxPending = maxPending;
    }

    @Override
    public int clearCache() {
        int size = cache.size();
        cache.clear();
        return size;
    }
}
