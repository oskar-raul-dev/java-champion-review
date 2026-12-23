package dev.raul.oskar.learning.java.gradleadvanced;

import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.provider.Property;

/**
 * La extensión del plugin: el bloque {@code checksums { ... }} del build de quien lo aplica. Con propiedades de la
 * Provider API ({@code Property}), el valor se lee tarde, al ejecutar, así que no importa en qué orden se configure.
 */
public abstract class ChecksumExtension {

    /** El algoritmo ({@code SHA-256} por defecto). */
    public abstract Property<String> getAlgorithm();

    /** Los archivos a los que se calcula el checksum. */
    public abstract ConfigurableFileCollection getSources();
}
