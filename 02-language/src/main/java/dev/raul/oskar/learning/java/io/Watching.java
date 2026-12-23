package dev.raul.oskar.learning.java.io;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * {@link WatchService}: avisos de archivos creados, modificados o borrados en un directorio (no en subdirectorios).
 * En Linux usa inotify; en macOS, el JDK sondea el directorio cada pocos segundos, así que el aviso puede tardar.
 */
public final class Watching {

    private Watching() {
    }

    /** Espera hasta {@code timeout} el primer archivo creado en {@code dir}; devuelve los nombres que vio. */
    public static List<String> firstCreated(Path dir, Runnable createSomething, Duration timeout)
            throws IOException, InterruptedException {
        try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
            dir.register(watcher, StandardWatchEventKinds.ENTRY_CREATE);
            createSomething.run();
            WatchKey key = watcher.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
            List<String> names = new ArrayList<>();
            if (key != null) {
                for (WatchEvent<?> event : key.pollEvents()) {
                    names.add(event.context().toString());
                }
                key.reset(); // sin reset, la clave no vuelve a avisar
            }
            return names;
        }
    }
}
