package dev.raul.oskar.learning.java.reflection;

import dev.raul.oskar.learning.java.reflection.Transactions.Transactional;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Un servicio con métodos transaccionales para el proxy de {@link Transactions}. */
public final class Orders implements OrderApi {

    public final List<String> placed = new ArrayList<>();

    @Override
    @Transactional
    public void place(String sku) {
        if (sku.isBlank()) {
            throw new IllegalArgumentException("SKU vacío"); // no comprobada: rollback
        }
        placed.add(sku);
    }

    /** Llama a {@code place} con {@code this}: esas llamadas no pasan por el proxy (autoinvocación). */
    @Override
    @Transactional
    public void placeAll(List<String> skus) {
        skus.forEach(this::place);
    }

    @Override
    @Transactional
    public void importFile(String name) throws IOException {
        throw new IOException("no existe " + name); // comprobada: ¡commit!
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void importStrict(String name) throws IOException {
        throw new IOException("no existe " + name); // comprobada, pero con rollbackFor: rollback
    }
}
