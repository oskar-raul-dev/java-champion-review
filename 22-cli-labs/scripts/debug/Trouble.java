import java.util.concurrent.CountDownLatch;

/** Dos problemas para comparar qué cuenta cada JVM: un {@code null} en una cadena de llamadas y un deadlock. */
public final class Trouble {

    static final class Address {
        String city;
    }

    static final class Customer {
        Address address = new Address();
    }

    private Trouble() {
    }

    public static void main(String[] args) throws Exception {
        if (args[0].equals("npe")) {
            Customer customer = new Customer();
            System.out.println(customer.address.city.length());
            return;
        }
        Object orders = new Object();
        Object stock = new Object();
        CountDownLatch both = new CountDownLatch(2);
        lock("pedidos", orders, stock, both);
        lock("almacén", stock, orders, both);
        Thread.sleep(30_000); // el script termina antes
        System.exit(0);
    }

    private static void lock(String name, Object first, Object second, CountDownLatch both) {
        Thread thread = new Thread(() -> {
            synchronized (first) {
                both.countDown();
                try {
                    both.await();
                } catch (InterruptedException e) {
                    return;
                }
                synchronized (second) {
                    System.out.println("no se llega");
                }
            }
        }, name);
        thread.setDaemon(true);
        thread.start();
    }
}
