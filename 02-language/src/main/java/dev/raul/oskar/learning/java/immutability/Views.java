package dev.raul.oskar.learning.java.immutability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Vista frente a copia. {@code Collections.unmodifiableList} es una <em>vista</em>: no se puede modificar a través de
 * ella, pero refleja los cambios de la lista de abajo. {@code List.of} [9] y {@code List.copyOf} [10] son
 * <em>copias</em> inmutables, sin {@code null}. Y {@code Stream.toList()} [16] no es igual a
 * {@code Collectors.toUnmodifiableList()} [10]: la primera acepta {@code null}.
 */
public final class Views {

    private Views() {
    }

    /** Devuelve la vista y la lista de abajo, para mostrar que la vista cambia cuando la de abajo cambia. */
    public static List<List<String>> viewAndBacking() {
        List<String> backing = new ArrayList<>(List.of("CAF-0001"));
        List<String> view = Collections.unmodifiableList(backing);
        return List.of(view, backing);
    }

    public static List<String> streamToList(Stream<String> s) {
        return s.toList();
    }

    public static List<String> collectUnmodifiable(Stream<String> s) {
        return s.collect(Collectors.toUnmodifiableList());
    }
}
