package dev.raul.oskar.learning.java.jar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JarTest {

    private static final FileTime EPOCH_2026 = FileTime.from(Instant.parse("2026-01-01T00:00:00Z"));

    /** Compila fuentes en memoria y devuelve los .class por ruta ({@code tienda/App.class}). */
    static Map<String, byte[]> compile(Path work, Map<String, String> sources) throws IOException {
        Path src = Files.createDirectories(work.resolve("src-" + System.nanoTime()));
        Path out = Files.createDirectories(work.resolve("out-" + System.nanoTime()));
        List<String> args = new java.util.ArrayList<>(List.of("--release", "21", "-d", out.toString()));
        for (var e : sources.entrySet()) {
            Path file = src.resolve(e.getKey().replace('.', '/') + ".java");
            Files.createDirectories(file.getParent());
            Files.writeString(file, e.getValue());
            args.add(file.toString());
        }
        int status = javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(String[]::new));
        assertThat(status).isZero();
        try (var files = Files.walk(out)) {
            return files.filter(Files::isRegularFile).collect(Collectors.toMap(
                    p -> out.relativize(p).toString().replace('\\', '/'), p -> {
                        try {
                            return Files.readAllBytes(p);
                        } catch (IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                    }));
        }
    }

    static String java(Path dir, String... args) throws Exception {
        List<String> command = new java.util.ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString()));
        command.addAll(List.of(args));
        Process p = new ProcessBuilder(command).directory(dir.toFile()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(30, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    @Nested
    class TheZipFormat {

        @Test
        void aHandWrittenParserReadsTheCentralDirectory(@TempDir Path tmp) throws Exception {
            Path jar = Jars.write(tmp.resolve("a.jar"), Jars.manifest(Map.of()),
                    Map.of("precios.txt", "CAF-0001=120.00\n".repeat(100).getBytes(StandardCharsets.UTF_8),
                            "logo.bin", new byte[] {1, 2, 3}), null, false);
            List<ZipReader.Entry> entries = ZipReader.centralDirectory(jar);
            assertThat(entries).extracting(ZipReader.Entry::name).containsExactly("META-INF/MANIFEST.MF", "logo.bin", "precios.txt");
            ZipReader.Entry prices = entries.get(2);
            assertThat(prices.deflated()).isTrue();
            assertThat(prices.size()).isEqualTo(1_600);
            assertThat(prices.compressedSize()).isLessThan(100); // texto repetido: comprime muchísimo
            try (JarFile real = new JarFile(jar.toFile())) {   // lo mismo que ve java.util.jar
                assertThat(real.getEntry("precios.txt").getCompressedSize()).isEqualTo(prices.compressedSize());
            }
        }

        @Test
        void storedEntriesAreNotCompressed(@TempDir Path tmp) throws Exception {
            Path jar = Jars.write(tmp.resolve("s.jar"), Jars.manifest(Map.of()), Map.of("a.txt", "aaaaaaaaaa".getBytes()), null, true);
            ZipReader.Entry a = ZipReader.centralDirectory(jar).get(1);
            assertThat(a.stored()).isTrue();
            assertThat(a.compressedSize()).isEqualTo(a.size()).isEqualTo(10);
        }

        @Test
        void jarUrlsAndTheZipFileSystem(@TempDir Path tmp) throws Exception {
            Path jar = Jars.write(tmp.resolve("u.jar"), Jars.manifest(Map.of()), Map.of("tienda/precios.txt", "120.00".getBytes()), null, false);
            URL url = URI.create("jar:" + jar.toUri() + "!/tienda/precios.txt").toURL(); // como las ve el classloader
            try (var in = url.openStream()) {
                assertThat(new String(in.readAllBytes(), StandardCharsets.UTF_8)).isEqualTo("120.00");
            }
            try (var fs = FileSystems.newFileSystem(jar)) {                                // NIO.2: el JAR como disco
                assertThat(Files.readString(fs.getPath("/tienda/precios.txt"))).isEqualTo("120.00");
            }
        }
    }

    @Nested
    class TheManifest {

        @Test
        void withoutTheFinalNewlineTheLastAttributeIsLost() throws IOException {
            var withoutNewline = new Manifest(new ByteArrayInputStream("Manifest-Version: 1.0\nMain-Class: tienda.App".getBytes()));
            var withNewline = new Manifest(new ByteArrayInputStream("Manifest-Version: 1.0\nMain-Class: tienda.App\n".getBytes()));
            assertThat(withoutNewline.getMainAttributes().getValue("Main-Class")).isNull(); // ¡se perdió!
            assertThat(withNewline.getMainAttributes().getValue("Main-Class")).isEqualTo("tienda.App");
        }

        @Test
        void longValuesWrapAt72BytesWithALeadingSpace() throws IOException {
            String classPath = "lib/" + String.join(" lib/", List.of("commons-lang3-3.18.0.jar", "jackson-databind-3.3.1.jar",
                    "jdbi3-core-3.56.0.jar", "mybatis-3.6.0.jar"));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Jars.manifest(Map.of("Class-Path", classPath)).write(out);
            List<String> lines = out.toString(StandardCharsets.UTF_8).lines().toList();
            assertThat(lines).allMatch(l -> l.getBytes(StandardCharsets.UTF_8).length <= 72);
            assertThat(lines).anyMatch(l -> l.startsWith(" ")); // la continuación empieza con un espacio
            assertThat(new Manifest(new ByteArrayInputStream(out.toByteArray())).getMainAttributes().getValue("Class-Path"))
                    .isEqualTo(classPath);
        }

        @Test
        void implementationVersionComesFromTheManifest(@TempDir Path tmp) throws Exception {
            Map<String, byte[]> classes = compile(tmp, Map.of("tienda.Version", "package tienda; public class Version {}"));
            Path jar = Jars.write(tmp.resolve("v.jar"), Jars.manifest(Map.of(
                    "Implementation-Title", "tienda", "Implementation-Version", "2.4.1")), classes, null, false);
            try (URLClassLoader loader = new URLClassLoader(new URL[] {jar.toUri().toURL()}, null)) {
                Package pkg = loader.loadClass("tienda.Version").getPackage();
                assertThat(pkg.getImplementationVersion()).isEqualTo("2.4.1"); // lo que leen los "--version" de muchas apps
            }
        }
    }

    @Nested
    class RunningJars {

        private Map<String, byte[]> app(Path tmp) throws IOException {
            return compile(tmp, Map.of(
                    "tienda.Lib", "package tienda; public class Lib { public static String hola() { return \"hola desde lib\"; } }",
                    "tienda.App", "package tienda; public class App { public static void main(String[] a) { System.out.println(Lib.hola()); } }"));
        }

        @Test
        void javaDashJarIgnoresTheClasspath(@TempDir Path tmp) throws Exception {
            Map<String, byte[]> classes = app(tmp);
            Jars.write(tmp.resolve("lib.jar"), Jars.manifest(Map.of()), Map.of("tienda/Lib.class", classes.get("tienda/Lib.class")), null, false);
            Jars.write(tmp.resolve("app.jar"), Jars.manifest(Map.of("Main-Class", "tienda.App")),
                    Map.of("tienda/App.class", classes.get("tienda/App.class")), null, false);
            assertThat(java(tmp, "-cp", "lib.jar", "-jar", "app.jar")).contains("NoClassDefFoundError: tienda/Lib"); // -cp no cuenta
            assertThat(java(tmp, "-cp", "app.jar" + java.io.File.pathSeparator + "lib.jar", "tienda.App")).contains("hola desde lib");

            Jars.write(tmp.resolve("app.jar"), Jars.manifest(Map.of("Main-Class", "tienda.App", "Class-Path", "lib.jar")),
                    Map.of("tienda/App.class", classes.get("tienda/App.class")), null, false);
            assertThat(java(tmp, "-jar", "app.jar")).contains("hola desde lib"); // con Class-Path en el manifiesto, sí
        }

        @Test
        void withDuplicateClassesTheClasspathOrderWins(@TempDir Path tmp) throws Exception {
            String hello = "package tienda; public class Hello { public static void main(String[] a) { System.out.println(Greeting.TEXT); } }";
            Map<String, byte[]> a = compile(tmp, Map.of("tienda.Greeting", "package tienda; public class Greeting { public static final String TEXT = new String(\"versión A\"); }", "tienda.Hello", hello));
            Map<String, byte[]> b = compile(tmp, Map.of("tienda.Greeting", "package tienda; public class Greeting { public static final String TEXT = new String(\"versión B\"); }"));
            Jars.write(tmp.resolve("a.jar"), Jars.manifest(Map.of()), a, null, false);
            Jars.write(tmp.resolve("b.jar"), Jars.manifest(Map.of()), b, null, false);
            String sep = java.io.File.pathSeparator;
            assertThat(java(tmp, "-cp", "a.jar" + sep + "b.jar", "tienda.Hello")).contains("versión A");
            assertThat(java(tmp, "-cp", "b.jar" + sep + "a.jar", "tienda.Hello")).contains("versión B"); // la primera que aparece
        }

        @Test
        void aShebangInFrontStillLeavesAValidJar(@TempDir Path tmp) throws Exception {
            Map<String, byte[]> classes = app(tmp);
            Path jar = Jars.write(tmp.resolve("app.jar"), Jars.manifest(Map.of("Main-Class", "tienda.App")), classes, null, false);
            Path script = tmp.resolve("tienda");
            byte[] header = "#!/bin/sh\nexec \"$JAVA\" -jar \"$0\" \"$@\"\n".getBytes(StandardCharsets.UTF_8);
            Files.write(script, concat(header, Files.readAllBytes(jar))); // el ZIP se lee desde el final: lo de adelante sobra
            assertThat(ZipReader.startsWithLocalHeader(script)).isFalse();
            assertThat(ZipReader.centralDirectory(script)).isNotEmpty();
            ProcessBuilder sh = new ProcessBuilder("sh", script.toString()).redirectErrorStream(true);
            sh.environment().put("JAVA", Path.of(System.getProperty("java.home"), "bin", "java").toString());
            Process p = sh.start();
            assertThat(new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8)).contains("hola desde lib");
            assertThat(p.waitFor(30, TimeUnit.SECONDS)).isTrue();
        }

        private static byte[] concat(byte[] a, byte[] b) {
            byte[] r = java.util.Arrays.copyOf(a, a.length + b.length);
            System.arraycopy(b, 0, r, a.length, b.length);
            return r;
        }
    }

    @Nested
    class MultiReleaseAndReproducible {

        @Test
        void aMultiReleaseJarServesTheVersionedEntry(@TempDir Path tmp) throws Exception {
            Path jar = Jars.write(tmp.resolve("mr.jar"), Jars.manifest(Map.of("Multi-Release", "true")), Map.of(
                    "tienda/motor.txt", "base (Java 8)".getBytes(),
                    "META-INF/versions/21/tienda/motor.txt", "con hilos virtuales (Java 21)".getBytes()), null, false);
            try (JarFile runtime = new JarFile(jar.toFile(), true, ZipFile.OPEN_READ, Runtime.version());
                 JarFile base = new JarFile(jar.toFile(), true, ZipFile.OPEN_READ, JarFile.baseVersion())) {
                assertThat(new String(runtime.getInputStream(runtime.getJarEntry("tienda/motor.txt")).readAllBytes())).contains("Java 21");
                assertThat(new String(base.getInputStream(base.getJarEntry("tienda/motor.txt")).readAllBytes())).contains("Java 8");
                assertThat(runtime.isMultiRelease()).isTrue();
            }
        }

        @Test
        void fixedTimestampsAndOrderMakeIdenticalBytes(@TempDir Path tmp) throws Exception {
            Map<String, byte[]> entries = new HashMap<>(Map.of("b.txt", "b".getBytes(), "a.txt", "a".getBytes()));
            Path one = Jars.write(tmp.resolve("1.jar"), Jars.manifest(Map.of()), entries, EPOCH_2026, false);
            Path two = Jars.write(tmp.resolve("2.jar"), Jars.manifest(Map.of()), entries, EPOCH_2026, false);
            Path later = Jars.write(tmp.resolve("3.jar"), Jars.manifest(Map.of()), entries,
                    FileTime.from(Instant.parse("2026-06-01T00:00:00Z")), false);
            assertThat(Files.mismatch(one, two)).isEqualTo(-1L);  // byte a byte iguales
            assertThat(Files.mismatch(one, later)).isNotEqualTo(-1L); // solo cambió la fecha
        }

        @Test
        void theJarToolInProcess(@TempDir Path tmp) throws Exception {
            Map<String, byte[]> classes = compile(tmp, Map.of("tienda.App", "package tienda; public class App { public static void main(String[] a) {} }"));
            Path classesDir = Files.createDirectories(tmp.resolve("classes/tienda"));
            Files.write(classesDir.resolve("App.class"), classes.get("tienda/App.class"));
            ToolProvider jar = ToolProvider.findFirst("jar").orElseThrow(); // la herramienta jar, sin lanzar otro proceso
            var out = new java.io.StringWriter();
            int status = jar.run(new PrintWriter(out), new PrintWriter(out), "--create", "--file", tmp.resolve("t.jar").toString(),
                    "--main-class", "tienda.App", "--date", "2026-01-01T00:00:00Z", "-C", tmp.resolve("classes").toString(), ".");
            assertThat(status).isZero();
            try (JarFile created = new JarFile(tmp.resolve("t.jar").toFile())) {
                assertThat(created.getManifest().getMainAttributes().getValue(Attributes.Name.MAIN_CLASS)).isEqualTo("tienda.App");
                assertThat(created.stream().map(JarEntry::getName)).contains("tienda/App.class");
            }
        }
    }

    @Nested
    class Safety {

        private byte[] zipWith(String name, byte[] content) throws IOException {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
                zip.putNextEntry(new ZipEntry(name));
                zip.write(content);
                zip.closeEntry();
            }
            return bytes.toByteArray();
        }

        @Test
        void zipSlipIsRejected(@TempDir Path tmp) throws Exception {
            byte[] evil = zipWith("../../fuera.txt", "x".getBytes());
            assertThatThrownBy(() -> SafeUnzip.extract(new ByteArrayInputStream(evil), tmp.resolve("destino"), 1_000))
                    .isInstanceOf(IOException.class).hasMessageContaining("zip slip");
            assertThat(tmp.getParent().resolve("fuera.txt")).doesNotExist();
            assertThat(SafeUnzip.extract(new ByteArrayInputStream(zipWith("ok/a.txt", "a".getBytes())), tmp.resolve("destino"), 1_000)).isEqualTo(1);
        }

        @Test
        void aSmallZipThatExpandsHugelyIsStopped(@TempDir Path tmp) throws Exception {
            byte[] bomb = zipWith("ceros.bin", new byte[10_000_000]); // 10 MB de ceros comprimen a unos KB
            assertThat(bomb.length).isLessThan(20_000);
            assertThatThrownBy(() -> SafeUnzip.extract(new ByteArrayInputStream(bomb), tmp.resolve("d"), 1_000_000))
                    .hasMessageContaining("zip bomb");
        }
    }
}
