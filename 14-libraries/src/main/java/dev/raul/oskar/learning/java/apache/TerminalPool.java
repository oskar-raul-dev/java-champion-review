package dev.raul.oskar.learning.java.apache;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.commons.pool2.BasePooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;

/** Un pool de terminales de pago con commons-pool2: el mismo motor que hay debajo de DBCP. */
public final class TerminalPool implements AutoCloseable {

    /** Algo caro de crear y que no se puede compartir entre hilos. */
    public static final class Terminal {
        private final int id;
        private boolean broken;
        private String customer;

        private Terminal(int id) {
            this.id = id;
        }

        public String charge(String newCustomer, long cents) {
            customer = newCustomer;
            return "T" + id + " cobró " + cents + " a " + customer;
        }

        public void breakDown() {
            broken = true;
        }

        public int id() {
            return id;
        }

        public String customer() {
            return customer;
        }
    }

    private final GenericObjectPool<Terminal> pool;

    public TerminalPool(int max, Duration maxWait) {
        AtomicInteger ids = new AtomicInteger();
        GenericObjectPoolConfig<Terminal> config = new GenericObjectPoolConfig<>();
        config.setMaxTotal(max);
        config.setMaxWait(maxWait); // sin esto, un pool agotado espera para siempre
        config.setTestOnBorrow(true);
        config.setJmxEnabled(false);
        pool = new GenericObjectPool<>(new BasePooledObjectFactory<>() {
            @Override
            public Terminal create() {
                return new Terminal(ids.incrementAndGet());
            }

            @Override
            public PooledObject<Terminal> wrap(Terminal terminal) {
                return new DefaultPooledObject<>(terminal);
            }

            /** Antes de prestarla: si está rota, el pool la descarta y crea otra. */
            @Override
            public boolean validateObject(PooledObject<Terminal> pooled) {
                return !pooled.getObject().broken;
            }

            /** Al devolverla: borra el estado del cliente anterior. */
            @Override
            public void passivateObject(PooledObject<Terminal> pooled) {
                pooled.getObject().customer = null;
            }
        }, config);
    }

    public Terminal borrow() throws Exception {
        return pool.borrowObject();
    }

    public void giveBack(Terminal terminal) {
        pool.returnObject(terminal);
    }

    public int idle() {
        return pool.getNumIdle();
    }

    @Override
    public void close() {
        pool.close();
    }
}
