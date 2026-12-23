package dev.raul.oskar.learning.java.mapping;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Una "entidad" con Lombok escrita como conviene en JPA: getters y setters, constructor vacío, {@code equals} y
 * {@code hashCode} solo por el id, y un {@code toString} que no recorre las relaciones (con {@code @Data} haría las
 * dos cosas mal).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "tags")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProductEntity {

    @EqualsAndHashCode.Include
    private Long id;
    private String sku;
    private String name;
    private long priceCents;
    private List<String> tags = new ArrayList<>();
}
