package dev.raul.oskar.learning.java.language25;

import module java.base;

/**
 * Module import declarations [25] (JEP 511): {@code import module java.base;} importa todos los paquetes que exporta
 * el módulo (aquí, {@code java.util}, {@code java.time}, {@code java.util.stream}…) en una línea. Útil en scripts y
 * prototipos; en código de producción, los imports explícitos dicen mejor de dónde viene cada tipo. Si dos módulos
 * importados exportan un tipo con el mismo nombre ({@code List} en {@code java.util} y en {@code java.awt}), usarlo es
 * ambiguo hasta importar ese tipo explícitamente.
 */
public final class ModuleImports {

    private ModuleImports() {
    }

    /** Usa {@code List}, {@code LocalDate} y {@code Collectors} sin un solo import de paquete. */
    public static String summary(List<LocalDate> deliveries) {
        return deliveries.stream().map(LocalDate::getDayOfWeek).map(Object::toString).collect(Collectors.joining(","));
    }
}
