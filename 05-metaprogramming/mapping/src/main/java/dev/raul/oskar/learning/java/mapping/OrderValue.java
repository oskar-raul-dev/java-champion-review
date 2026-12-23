package dev.raul.oskar.learning.java.mapping;

import java.util.List;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;
import lombok.With;

/**
 * {@code @Value}: clase final, campos privados y finales, getters, {@code equals}, {@code hashCode} y {@code toString}.
 * Lo que hoy hace un record, más dos cosas que el record no trae: {@code @Builder} (con {@code @Singular} para las
 * listas y {@code toBuilder}) y {@code @With} para copias con un campo cambiado.
 */
@Value
@With
@Builder(toBuilder = true)
public class OrderValue {
    String customer;
    @Singular("sku") // "skus" no se singulariza solo: se le dice el nombre del método de un elemento
    List<String> skus;
    long totalCents;
}
