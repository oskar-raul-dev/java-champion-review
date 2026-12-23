package dev.raul.oskar.learning.java.reflection;

/** Una clase normal de la Tienda para inspeccionar: un campo privado, uno final, uno estático y un constructor privado. */
public final class Product {

    public static final String CURRENCY = "MXN";
    private static int created;

    private final String sku;
    private long priceCents;

    public Product(String sku, long priceCents) {
        this.sku = sku;
        this.priceCents = priceCents;
        created++;
    }

    @SuppressWarnings("unused") // lo usa la reflexión
    private Product(String sku) {
        this(sku, 0);
    }

    public String sku() {
        return sku;
    }

    public long priceCents() {
        return priceCents;
    }

    public void discount(int percent) {
        priceCents = priceCents * (100 - percent) / 100;
    }

    public static int created() {
        return created;
    }
}
