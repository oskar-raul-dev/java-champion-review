package dev.raul.oskar.learning.java.agents.demo;

/** La "aplicación" que el agente instrumenta sin tocar su código fuente. */
public final class Shop {

    public long price(String sku) {
        return sku.startsWith("CAF") ? 12_000 : 8_500;
    }

    public long total(String... skus) {
        long total = 0;
        for (String sku : skus) {
            total += price(sku);
        }
        return total;
    }

    public String version() {
        return "v1";
    }
}
