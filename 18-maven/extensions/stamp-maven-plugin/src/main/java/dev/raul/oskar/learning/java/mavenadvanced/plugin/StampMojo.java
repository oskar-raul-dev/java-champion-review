package dev.raul.oskar.learning.java.mavenadvanced.plugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;

/**
 * Un mojo que genera una clase {@code BuildInfo} con datos del proyecto (nombre, versión y número de dependencias) y
 * la agrega a las fuentes del build: lo que hacen los plugins que generan código (OpenAPI, protobuf, jOOQ). Corre en
 * {@code generate-sources}, antes de compilar.
 */
@Mojo(name = "stamp", defaultPhase = LifecyclePhase.GENERATE_SOURCES, requiresDependencyResolution = ResolutionScope.COMPILE,
        threadSafe = true)
public final class StampMojo extends AbstractMojo {

    /** El proyecto que se está construyendo; Maven lo inyecta. */
    @Parameter(defaultValue = "${project}", readonly = true, required = true)
    private MavenProject project;

    /** El paquete de la clase generada; obligatorio. Se puede pasar con {@code -Dstamp.package=...}. */
    @Parameter(property = "stamp.package", required = true)
    private String packageName;

    /** Dónde escribir el código generado. */
    @Parameter(defaultValue = "${project.build.directory}/generated-sources/stamp")
    private Path outputDirectory;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        if (!packageName.matches("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)*")) {
            // MojoFailureException: el usuario configuró algo mal ("BUILD FAILURE")
            throw new MojoFailureException("stamp.package no es un paquete válido: " + packageName);
        }
        Path file = outputDirectory.resolve(packageName.replace('.', '/')).resolve("BuildInfo.java");
        String source = """
                package %s;

                /** Generada por stamp-maven-plugin: no editar. */
                public final class BuildInfo {
                    public static final String NAME = "%s";
                    public static final String VERSION = "%s";
                    public static final int DEPENDENCIES = %d;

                    private BuildInfo() {
                    }
                }
                """.formatted(packageName, project.getArtifactId(), project.getVersion(), project.getArtifacts().size());
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, source, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // MojoExecutionException: algo inesperado falló ("BUILD ERROR")
            throw new MojoExecutionException("no se pudo escribir " + file, e);
        }
        project.addCompileSourceRoot(outputDirectory.toString()); // sin esto, el compilador no la vería
        getLog().info("BuildInfo generada en " + file + " (" + project.getArtifacts().size() + " dependencias)");
    }
}
