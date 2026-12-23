package dev.raul.oskar.learning.java.serialization;

import java.io.Serial;
import java.io.Serializable;

/**
 * Un singleton serializable deja de serlo: deserializar crea otra instancia. {@code readResolve} devuelve la instancia
 * canónica en lugar de la recién leída (EJ-89). Un {@code enum} lo resuelve solo: la serialización de enums guarda el
 * nombre y devuelve la constante existente (EJ-3).
 */
public final class Singletons {

    private Singletons() {
    }

    public static final class PlainConfig implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        public static final PlainConfig INSTANCE = new PlainConfig();

        private PlainConfig() {
        }
    }

    public static final class ResolvedConfig implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        public static final ResolvedConfig INSTANCE = new ResolvedConfig();

        private ResolvedConfig() {
        }

        @Serial
        private Object readResolve() {
            return INSTANCE;
        }
    }

    public enum EnumConfig {
        INSTANCE
    }
}
