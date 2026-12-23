package dev.raul.oskar.learning.java.peaa;

/**
 * La entidad del <b>Domain Model</b>: reglas y estado, y ni una línea de SQL. La persistencia la hace un
 * {@link ProductMapper} desde afuera (Data Mapper), así que el dominio no sabe que hay una base.
 */
public final class Product {

    private final Long id;
    private final String sku;
    private Money price;
    private final long version;

    public Product(Long id, String sku, Money price, long version) {
        this.id = id;
        this.sku = sku;
        this.price = price;
        this.version = version;
    }

    public void discount(int percent) {
        if (percent < 0 || percent > 50) {
            throw new IllegalArgumentException("descuento fuera de rango: " + percent); // la regla vive aquí
        }
        price = price.percentOff(percent);
    }

    public Long id() {
        return id;
    }

    public String sku() {
        return sku;
    }

    public Money price() {
        return price;
    }

    public long version() {
        return version;
    }
}
