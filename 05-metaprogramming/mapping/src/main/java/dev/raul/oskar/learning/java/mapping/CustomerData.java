package dev.raul.oskar.learning.java.mapping;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * {@code @Data}: getters, setters, {@code equals} y {@code hashCode} con <em>todos</em> los campos. Mutable y con
 * hash que cambia: si se usa como clave de un {@code HashMap} o elemento de un {@code HashSet} y se modifica, se
 * "pierde" (lo muestra {@code MappingTest}).
 */
@Data
@AllArgsConstructor
public class CustomerData {
    private String email;
    private String name;
}
