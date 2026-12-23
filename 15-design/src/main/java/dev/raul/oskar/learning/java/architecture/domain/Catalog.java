package dev.raul.oskar.learning.java.architecture.domain;

import java.util.OptionalLong;

/** Puerto de salida: de dónde salen los precios. El dominio define la interfaz; un adaptador la implementa. */
public interface Catalog {
    OptionalLong priceOf(String sku);
}
