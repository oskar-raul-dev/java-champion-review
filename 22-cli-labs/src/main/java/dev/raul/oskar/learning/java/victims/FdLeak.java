package dev.raul.oskar.learning.java.victims;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Víctima "fuga de descriptores": abre el mismo archivo una y otra vez sin cerrarlo. Con un límite bajo
 * ({@code ulimit -n 256}) termina en {@code IOException: Too many open files}; antes de eso, {@code lsof -p <pid>}
 * muestra cientos de líneas con el mismo archivo y en Linux {@code ls /proc/<pid>/fd | wc -l} las cuenta.
 *
 * <p>Argumento opcional: archivos por segundo (por defecto 0, sin pausa).
 */
public final class FdLeak {

    static final List<FileInputStream> OPEN = new ArrayList<>();

    private FdLeak() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        int perSecond = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        Path file = Files.createTempFile("fdleak", ".txt");
        file.toFile().deleteOnExit();
        Victim.ready("fdleak");
        try {
            while (true) {
                OPEN.add(new FileInputStream(file.toFile())); // sin try-with-resources
                if (perSecond > 0 && OPEN.size() % perSecond == 0) {
                    System.out.println("abiertos: " + OPEN.size());
                    Thread.sleep(1000);
                }
            }
        } catch (IOException e) {
            System.out.println("tras " + OPEN.size() + " archivos: " + e.getMessage());
            System.exit(1);
        }
    }
}
