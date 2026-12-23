package dev.raul.oskar.learning.java.mapping;

import java.util.List;

/** Recorrido de la lección {@code mapping}: Lombok genera la entidad y MapStruct el mapper, los dos al compilar. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ProductEntity entity = new ProductEntity(1L, "CAF-0001", "Café de Chiapas", 12_000, List.of("café"));
        System.out.println("Entidad (Lombok): " + entity);
        System.out.println("DTO (MapStruct):  " + ProductMapper.INSTANCE.toDto(entity));
        System.out.println("Implementación:   " + ProductMapper.INSTANCE.getClass().getName());
    }
}
