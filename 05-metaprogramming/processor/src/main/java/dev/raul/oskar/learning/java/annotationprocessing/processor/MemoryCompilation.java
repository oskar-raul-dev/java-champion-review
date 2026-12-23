package dev.raul.oskar.learning.java.annotationprocessing.processor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.annotation.processing.Processor;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/**
 * El resultado de compilar fuentes en memoria con procesadores: la forma de probar un procesador sin tocar el disco,
 * como hace la librería compile-testing.
 *
 * @param success     si compiló
 * @param diagnostics errores y avisos, los del procesador incluidos
 * @param outputs     lo escrito, por ruta: {@code .java} generados, {@code .class} y recursos
 */
public record MemoryCompilation(boolean success, List<Diagnostic<? extends JavaFileObject>> diagnostics,
        Map<String, byte[]> outputs) {

    /** Compila {@code sources} (nombre de clase → código) con {@code processors}, que se corren tal cual. */
    public static MemoryCompilation compile(Map<String, String> sources, List<? extends Processor> processors,
            String... options) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        Map<String, Output> outputs = new TreeMap<>();
        List<String> arguments = new ArrayList<>(List.of("-classpath", ownClasses()));
        arguments.addAll(List.of(options));
        List<JavaFileObject> units = new ArrayList<>();
        sources.forEach((name, code) -> units.add(new Source(name, code)));
        try (JavaFileManager files = new Files(compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8), outputs)) {
            JavaCompiler.CompilationTask task = compiler.getTask(null, files, diagnostics, arguments, null, units);
            task.setProcessors(processors);
            boolean success = task.call();
            Map<String, byte[]> bytes = new TreeMap<>();
            outputs.forEach((path, output) -> bytes.put(path, output.bytes.toByteArray()));
            return new MemoryCompilation(success, List.copyOf(diagnostics.getDiagnostics()), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** El contenido de texto de un archivo generado. */
    public String text(String path) {
        byte[] bytes = outputs.get(path);
        if (bytes == null) {
            throw new IllegalArgumentException("No se generó " + path + "; hay " + outputs.keySet());
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public List<String> errors() {
        return diagnostics.stream().filter(d -> d.getKind() == Diagnostic.Kind.ERROR).map(d -> d.getMessage(null)).toList();
    }

    /** Carga una de las clases compiladas en un classloader nuevo. */
    public Class<?> load(String className) throws ClassNotFoundException {
        return new ClassLoader(MemoryCompilation.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                byte[] bytes = outputs.get(name.replace('.', '/') + ".class");
                if (bytes == null) {
                    throw new ClassNotFoundException(name);
                }
                return defineClass(name, bytes, 0, bytes.length);
            }
        }.loadClass(className);
    }

    /** Las anotaciones de esta lección; no {@code java.class.path}, que con {@code exec:java} es el de Maven. */
    private static String ownClasses() {
        try {
            return Path.of(GenerateBuilder.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class Source extends SimpleJavaFileObject {
        private final String code;

        Source(String className, String code) {
            super(URI.create("string:///" + className.replace('.', '/') + ".java"), Kind.SOURCE);
            this.code = code;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return code;
        }
    }

    /** Un archivo de salida que también se puede leer: lo generado en una ronda es la entrada de la siguiente. */
    private static final class Output extends SimpleJavaFileObject {
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Output(String path, Kind kind) {
            super(URI.create("mem:///" + path), kind);
        }

        @Override
        public OutputStream openOutputStream() {
            return bytes;
        }

        @Override
        public InputStream openInputStream() {
            return new ByteArrayInputStream(bytes.toByteArray());
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return bytes.toString(StandardCharsets.UTF_8);
        }
    }

    private static final class Files extends ForwardingJavaFileManager<JavaFileManager> {
        private final Map<String, Output> outputs;

        Files(JavaFileManager standard, Map<String, Output> outputs) {
            super(standard);
            this.outputs = outputs;
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String className, JavaFileObject.Kind kind, FileObject sibling) {
            return outputs.computeIfAbsent(className.replace('.', '/') + kind.extension, path -> new Output(path, kind));
        }

        @Override
        public FileObject getFileForOutput(Location location, String packageName, String relativeName, FileObject sibling) {
            String path = packageName.isEmpty() ? relativeName : packageName.replace('.', '/') + "/" + relativeName;
            return outputs.computeIfAbsent(path, p -> new Output(p, JavaFileObject.Kind.OTHER));
        }
    }
}
