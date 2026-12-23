package dev.raul.oskar.learning.java.gof;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patrones estructurales: Adapter, Decorator, Proxy y Composite, con el dominio de la Tienda.
 */
public final class Structural {

    private Structural() {
    }

    // --- Adapter -----------------------------------------------------------------------------------------------

    /** La interfaz que espera la Tienda. */
    public interface PaymentGateway {
        boolean charge(String orderId, long cents);
    }

    /** Una pasarela de terceros con otra API (pesos en {@code double}, respuesta como texto). No se puede cambiar. */
    public static final class LegacyBankClient {
        public String submit(String reference, double pesos) {
            return pesos > 0 && pesos <= 100_000 ? "OK|" + reference : "REJECTED|" + reference;
        }
    }

    /** Adapter: implementa la interfaz de la Tienda traduciendo a la de terceros (como {@code InputStreamReader}). */
    public static final class BankGatewayAdapter implements PaymentGateway {
        private final LegacyBankClient client;

        public BankGatewayAdapter(LegacyBankClient client) {
            this.client = client;
        }

        @Override
        public boolean charge(String orderId, long cents) {
            return client.submit(orderId, cents / 100.0).startsWith("OK|");
        }
    }

    // --- Decorator ---------------------------------------------------------------------------------------------

    /** El precio de un pedido; los decoradores agregan reglas sin tocar la base (como {@code java.io}). */
    @FunctionalInterface
    public interface PriceCalculator {
        long cents(long grossCents);

        /** Decorator con funciones: componer en lugar de una jerarquía de subclases por combinación. */
        default PriceCalculator then(PriceCalculator next) {
            return gross -> next.cents(cents(gross));
        }
    }

    public static PriceCalculator base() {
        return gross -> gross;
    }

    public static PriceCalculator discount(int percent) {
        return gross -> gross * (100 - percent) / 100;
    }

    public static PriceCalculator tax(int percent) {
        return net -> net + net * percent / 100;
    }

    // --- Proxy -------------------------------------------------------------------------------------------------

    public interface Catalog {
        long priceOf(String sku);
    }

    /** El catálogo "remoto": cada consulta cuesta (y se cuenta). */
    public static final class RemoteCatalog implements Catalog {
        private final AtomicInteger calls = new AtomicInteger();

        @Override
        public long priceOf(String sku) {
            calls.incrementAndGet();
            return 10_000L + Math.abs(sku.hashCode() % 900) * 100L;
        }

        public int calls() {
            return calls.get();
        }
    }

    /**
     * Proxy: misma interfaz, controla el acceso al objeto real; aquí, una caché. Otros proxies: perezoso, remoto, de
     * permisos, o el de {@code @Transactional} (lección {@code persistence}).
     */
    public static final class CachingCatalog implements Catalog {
        private final Catalog target;
        private final Map<String, Long> cache = new HashMap<>();

        public CachingCatalog(Catalog target) {
            this.target = target;
        }

        @Override
        public long priceOf(String sku) {
            return cache.computeIfAbsent(sku, target::priceOf);
        }
    }

    // --- Composite ---------------------------------------------------------------------------------------------

    /** Composite: un producto o un paquete de productos (y paquetes) se tratan igual. */
    public sealed interface CatalogItem permits Product, Bundle {
        long priceCents();
    }

    public record Product(String sku, long priceCents) implements CatalogItem {
    }

    /** Un paquete cuesta la suma de sus partes menos un descuento; puede contener otros paquetes. */
    public record Bundle(String name, List<CatalogItem> items, int discountPercent) implements CatalogItem {
        public Bundle {
            items = List.copyOf(items);
        }

        @Override
        public long priceCents() {
            long sum = items.stream().mapToLong(CatalogItem::priceCents).sum();
            return sum * (100 - discountPercent) / 100;
        }
    }
}
