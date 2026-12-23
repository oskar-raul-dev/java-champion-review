package dev.raul.oskar.learning.java.mapping;

import java.math.BigDecimal;
import java.util.List;

/** El DTO de salida: un record con el precio en pesos y las etiquetas en una lista inmutable. */
public record ProductDto(String sku, String name, BigDecimal price, List<String> tags) {

    /** El mapeo a mano: una fábrica estática, sin librerías. Para pocos campos, suele ser lo más claro. */
    public static ProductDto from(ProductEntity e) {
        return new ProductDto(e.getSku(), e.getName(), BigDecimal.valueOf(e.getPriceCents(), 2), List.copyOf(e.getTags()));
    }
}
