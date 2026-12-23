package dev.raul.oskar.learning.java.gradleadvanced;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileType;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.ChangeType;
import org.gradle.work.FileChange;
import org.gradle.work.Incremental;
import org.gradle.work.InputChanges;

/**
 * Una tarea propia bien declarada: entradas ({@code @InputFiles}, {@code @Input}) y salidas ({@code @OutputDirectory})
 * explícitas. Con eso Gradle sabe cuándo está al día ({@code UP-TO-DATE}), puede traer el resultado de la caché
 * ({@code FROM-CACHE}, por {@code @CacheableTask}) y, con {@code InputChanges}, procesar solo los archivos que
 * cambiaron (incremental).
 */
@CacheableTask
public abstract class ChecksumTask extends DefaultTask {

    @InputFiles
    @Incremental
    @PathSensitive(PathSensitivity.NAME_ONLY) // solo el nombre cuenta: el mismo archivo en otra ruta da el mismo resultado
    public abstract ConfigurableFileCollection getSources();

    @Input
    public abstract Property<String> getAlgorithm();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    @TaskAction
    public void run(InputChanges changes) {
        String extension = getAlgorithm().get().replace("-", "").toLowerCase(Locale.ROOT);
        int processed = 0;
        int removed = 0;
        for (FileChange change : changes.getFileChanges(getSources())) {
            if (change.getFileType() == FileType.DIRECTORY) {
                continue;
            }
            Path target = getOutputDirectory().get().getAsFile().toPath().resolve(change.getFile().getName() + "." + extension);
            try {
                if (change.getChangeType() == ChangeType.REMOVED) {
                    Files.deleteIfExists(target);
                    removed++;
                } else {
                    Files.writeString(target, digest(change.getFile().toPath()) + "\n");
                    processed++;
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        getLogger().lifecycle("checksums: {} procesados, {} borrados ({})",
                processed, removed, changes.isIncremental() ? "incremental" : "completo");
    }

    private String digest(Path file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance(getAlgorithm().get());
            return HexFormat.of().formatHex(md.digest(Files.readAllBytes(file)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("algoritmo desconocido: " + getAlgorithm().get(), e);
        }
    }
}
