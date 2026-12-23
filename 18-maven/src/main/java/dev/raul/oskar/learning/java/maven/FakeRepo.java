package dev.raul.oskar.learning.java.maven;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

/**
 * Un repositorio Maven "falso" en disco con artefactos inventados ({@code fake:c:1.0}…), con la misma estructura que
 * Maven Central: {@code grupo/artefacto/versión/artefacto-versión.pom} y {@code .jar}. Sirve para armar grafos de
 * dependencias y ver cómo los resuelve Maven.
 */
public final class FakeRepo {

    public static final String GROUP = "fake";

    private final Path root;

    public FakeRepo(Path root) throws IOException {
        this.root = Files.createDirectories(root);
    }

    public Path root() {
        return root;
    }

    /** Publica {@code fake:artifact:version} con estas dependencias ({@code "c:2.0"}, o {@code "c:2.0:test"}). */
    public FakeRepo publish(String artifact, String version, String... dependencies) throws IOException {
        Path dir = Files.createDirectories(root.resolve(GROUP).resolve(artifact).resolve(version));
        Files.writeString(dir.resolve(artifact + "-" + version + ".pom"), Poms.pom(GROUP, artifact, version, "jar", "", dependencies));
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(dir.resolve(artifact + "-" + version + ".jar")), new Manifest())) {
            jar.flush();
        }
        return this;
    }

    /** Publica un BOM: un POM con {@code dependencyManagement} y nada más. */
    public FakeRepo publishBom(String artifact, String version, String... managed) throws IOException {
        Path dir = Files.createDirectories(root.resolve(GROUP).resolve(artifact).resolve(version));
        Files.writeString(dir.resolve(artifact + "-" + version + ".pom"),
                Poms.pom(GROUP, artifact, version, "pom", Poms.dependencyManagement(managed)));
        return this;
    }
}
