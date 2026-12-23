package dev.raul.oskar.learning.java.gradleadvanced;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.TaskProvider;

/**
 * El plugin: crea la extensión {@code checksums} y registra la tarea {@code checksums} conectada a ella. Todo
 * perezoso: {@code register} (no {@code create}) y valores conectados con providers, así que si nadie pide la tarea,
 * no se configura.
 */
public final class ChecksumPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        ChecksumExtension extension = project.getExtensions().create("checksums", ChecksumExtension.class);
        extension.getAlgorithm().convention("SHA-256");

        TaskProvider<ChecksumTask> task = project.getTasks().register("checksums", ChecksumTask.class, t -> {
            t.getLogger().info("[checksums] configurando la tarea"); // solo si alguien la necesita
            t.setGroup("tienda");
            t.setDescription("Calcula un checksum por archivo");
            t.getSources().from(extension.getSources());
            t.getAlgorithm().set(extension.getAlgorithm());   // conectados: se lee al ejecutar
            t.getOutputDirectory().convention(project.getLayout().getBuildDirectory().dir("checksums"));
        });
        project.getPluginManager().withPlugin("base", base ->
                project.getTasks().named("assemble").configure(a -> a.dependsOn(task)));
    }
}
