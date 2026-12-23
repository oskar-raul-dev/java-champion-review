package dev.raul.oskar.learning.java.reflection;

import java.io.IOException;
import java.util.List;

/** La interfaz de {@link Orders} que implementa el proxy JDK (que solo sabe implementar interfaces). */
public interface OrderApi {
    void place(String sku);

    void placeAll(List<String> skus);

    void importFile(String name) throws IOException;

    void importStrict(String name) throws IOException;
}
