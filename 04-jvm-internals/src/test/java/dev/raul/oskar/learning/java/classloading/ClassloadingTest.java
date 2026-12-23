package dev.raul.oskar.learning.java.classloading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClassloadingTest {

    /** Compila fuentes (nombre de clase → código) a un directorio nuevo; el classpath de las pruebas está disponible. */
    static Path compile(Path work, Map<String, String> sources) throws IOException {
        Path src = Files.createDirectories(work.resolve("src-" + System.nanoTime()));
        Path out = Files.createDirectories(work.resolve("out-" + System.nanoTime()));
        List<String> args = new ArrayList<>(List.of("-d", out.toString(), "-cp", System.getProperty("java.class.path")));
        for (var e : sources.entrySet()) {
            Path file = src.resolve(e.getKey().replace('.', '/') + ".java");
            Files.createDirectories(file.getParent());
            Files.writeString(file, e.getValue());
            args.add(file.toString());
        }
        assertThat(ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(String[]::new))).isZero();
        return out;
    }

    static String greeter(String text) {
        return "package plugin; public class Greeter implements java.util.function.Supplier<String> {"
                + " public String get() { return \"" + text + "\"; } }";
    }

    @Nested
    class Initialization {

        @BeforeEach
        void clear() {
            InitOrder.LOG.clear();
        }

        @Test
        void loadingIsNotInitializing() throws Exception {
            ClassLoader app = getClass().getClassLoader();
            // otra copia de la clase, en un loader propio, para que nadie la haya inicializado antes
            Class.forName(InitOrder.class.getName() + "$Catalog", false, app);
            InitOrder.Catalog[] array = new InitOrder.Catalog[3]; // crear un arreglo tampoco
            assertThat(array).hasSize(3);
            assertThat(InitOrder.Catalog.CURRENCY).isEqualTo("MXN"); // una constante: javac la copió aquí
            assertThat(InitOrder.LOG).doesNotContain("Catalog");
        }

        @Test
        void theFirstActiveUseRunsStaticInitializersParentFirst() {
            int downloads = InitOrder.DigitalCatalog.downloads; // uso activo de la subclase
            assertThat(downloads).isZero();
            assertThat(InitOrder.LOG).containsSubsequence("Catalog", "DigitalCatalog"); // el padre primero
        }

        @Test
        void implementingAnInterfaceDoesNotInitializeIt() {
            new InitOrder.Shop();
            assertThat(InitOrder.LOG).contains("Shop").doesNotContain("Rates");
            assertThat(InitOrder.Rates.VAT).isEqualTo(16);       // leer su campo no constante, sí
            assertThat(InitOrder.LOG).contains("Rates");
        }
    }

    @Nested
    class Hierarchy {

        @Test
        void bootstrapPlatformAndApplication() {
            assertThat(String.class.getClassLoader()).isNull();                                    // bootstrap
            assertThat(java.sql.Driver.class.getClassLoader().getName()).isEqualTo("platform");    // módulo java.sql
            assertThat(Loaders.chain(ClassLoader.getSystemClassLoader())).containsExactly("app", "platform", "bootstrap");
        }

        @Test
        void sameNameInTwoLoadersMeansTwoDifferentClasses(@TempDir Path tmp) throws Exception {
            Path dir = compile(tmp, Map.of("plugin.Greeter", greeter("hola")));
            try (URLClassLoader a = new URLClassLoader(new URL[] {dir.toUri().toURL()}, null);
                 URLClassLoader b = new URLClassLoader(new URL[] {dir.toUri().toURL()}, null)) {
                Class<?> fromA = a.loadClass("plugin.Greeter");
                Class<?> fromB = b.loadClass("plugin.Greeter");
                assertThat(fromA.getName()).isEqualTo(fromB.getName());
                assertThat(fromA).isNotEqualTo(fromB); // una clase es (nombre, classloader)
                Object instance = fromA.getConstructor().newInstance();
                assertThatThrownBy(() -> fromB.cast(instance)).isInstanceOf(ClassCastException.class)
                        .hasMessage("Cannot cast plugin.Greeter to plugin.Greeter"); // el mismo nombre, otra clase
            }
        }

        @Test
        void childFirstLetsAPluginOverrideTheParentsVersion(@TempDir Path tmp) throws Exception {
            Path parentDir = compile(tmp, Map.of("plugin.Greeter", greeter("versión del padre")));
            Path childDir = compile(tmp, Map.of("plugin.Greeter", greeter("versión del plugin")));
            try (URLClassLoader parent = new URLClassLoader(new URL[] {parentDir.toUri().toURL()}, getClass().getClassLoader());
                 URLClassLoader parentFirst = new URLClassLoader(new URL[] {childDir.toUri().toURL()}, parent);
                 Loaders.ChildFirst childFirst = new Loaders.ChildFirst("plugin", childDir, parent)) {
                assertThat(say(parentFirst)).isEqualTo("versión del padre"); // delegación normal: el padre gana
                assertThat(say(childFirst)).isEqualTo("versión del plugin"); // como una webapp en Tomcat
            }
        }

        @SuppressWarnings("unchecked")
        private String say(ClassLoader loader) throws Exception {
            return ((Supplier<String>) loader.loadClass("plugin.Greeter").getConstructor().newInstance()).get();
        }
    }

    @Nested
    class PluginsAndReload {

        @Test
        void hotReloadIsANewClassloader(@TempDir Path tmp) throws Exception {
            Path v1 = compile(tmp, Map.of("plugin.Greeter", greeter("v1")));
            Path v2 = compile(tmp, Map.of("plugin.Greeter", greeter("v2")));
            Supplier<?> old;
            try (URLClassLoader first = new URLClassLoader(new URL[] {v1.toUri().toURL()}, getClass().getClassLoader())) {
                old = (Supplier<?>) first.loadClass("plugin.Greeter").getConstructor().newInstance();
            }
            try (URLClassLoader second = new URLClassLoader(new URL[] {v2.toUri().toURL()}, getClass().getClassLoader())) {
                Supplier<?> reloaded = (Supplier<?>) second.loadClass("plugin.Greeter").getConstructor().newInstance();
                assertThat(reloaded.get()).isEqualTo("v2");
                assertThat(old.get()).isEqualTo("v1"); // las instancias viejas siguen siendo de la versión vieja
            }
        }

        @Test
        void anUnreferencedLoaderIsCollectedButAStaticReferenceLeaksIt(@TempDir Path tmp) throws Exception {
            Path dir = compile(tmp, Map.of("plugin.Greeter", greeter("x")));
            assertThat(collectable(dir, false)).as("sin referencias, el loader se recolecta").isTrue();
            assertThat(collectable(dir, true)).as("un mapa estático del padre lo retiene").isFalse();
            LEAKS.clear();
        }

        static final Map<String, Object> LEAKS = new HashMap<>(); // un "registro" global en el classloader padre

        private boolean collectable(Path dir, boolean leak) throws Exception {
            WeakReference<ClassLoader> ref = useAPlugin(dir, leak);
            for (int i = 0; i < 20 && ref.get() != null; i++) {
                System.gc();
                TimeUnit.MILLISECONDS.sleep(50);
            }
            return ref.get() == null;
        }

        /** En su propio método: al volver, no queda ninguna variable local apuntando al loader ni a sus objetos. */
        private WeakReference<ClassLoader> useAPlugin(Path dir, boolean leak) throws Exception {
            URLClassLoader loader = new URLClassLoader(new URL[] {dir.toUri().toURL()}, getClass().getClassLoader());
            Object instance = loader.loadClass("plugin.Greeter").getConstructor().newInstance();
            if (leak) {
                LEAKS.put("greeter", instance); // instancia → su clase → su loader: nada se puede soltar
            }
            loader.close();
            return new WeakReference<>(loader);
        }

        @Test
        void serviceLoaderFindsImplementationsInAClassloader(@TempDir Path tmp) throws Exception {
            Path dir = compile(tmp, Map.of("plugin.Greeter", greeter("desde un servicio")));
            Path services = Files.createDirectories(dir.resolve("META-INF/services"));
            Files.writeString(services.resolve("java.util.function.Supplier"), "plugin.Greeter\n");
            try (URLClassLoader loader = new URLClassLoader(new URL[] {dir.toUri().toURL()}, getClass().getClassLoader())) {
                List<Object> found = new ArrayList<>();
                ServiceLoader.load(Supplier.class, loader).forEach(s -> found.add(s.get()));
                assertThat(found).containsExactly("desde un servicio");
            }
        }

        @Test
        void hiddenClassesHaveNoNameToLookUp(@TempDir Path tmp) throws Exception {
            Path dir = compile(tmp, Map.of("dev.raul.oskar.learning.java.classloading.Hidden",
                    "package dev.raul.oskar.learning.java.classloading; public class Hidden { public String toString() { return \"oculta\"; } }"));
            byte[] bytes = Files.readAllBytes(dir.resolve("dev/raul/oskar/learning/java/classloading/Hidden.class"));
            Class<?> hidden = MethodHandles.lookup().defineHiddenClass(bytes, true).lookupClass();
            assertThat(hidden.isHidden()).isTrue();
            assertThat(hidden.getName()).contains("Hidden/0x");                     // un nombre que no se puede escribir
            assertThat(hidden.getConstructor().newInstance().toString()).isEqualTo("oculta");
            assertThatThrownBy(() -> Class.forName(hidden.getName())).isInstanceOf(ClassNotFoundException.class);
        }
    }

    @Nested
    class Cds {

        private String run(Path dir, String... flags) throws Exception {
            List<String> cmd = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString()));
            cmd.addAll(List.of(flags));
            cmd.addAll(List.of("-cp", dir.toString(), "plugin.App"));
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
            return out;
        }

        @Test
        void theJdkClassesComeFromTheDefaultCdsArchiveAndAppCdsAddsYours(@TempDir Path tmp) throws Exception {
            Path classes = compile(tmp, Map.of("plugin.App", "package plugin; public class App { public static void main(String[] a) { System.out.println(\"listo\"); } }"));
            Path dir = tmp.resolve("app.jar"); // AppCDS solo archiva clases que vienen de JARs, no de directorios
            assertThat(java.util.spi.ToolProvider.findFirst("jar").orElseThrow()
                    .run(System.out, System.err, "--create", "--file", dir.toString(), "-C", classes.toString(), ".")).isZero();
            String plain = run(dir, "-Xlog:class+load=info");
            assertThat(plain).contains("java.lang.Object source: shared objects file")   // CDS por defecto [12]
                    .containsPattern("plugin.App source: file:.*app.jar");               // la tuya, del JAR en disco
            Path archive = tmp.resolve("app.jsa");
            run(dir, "-XX:ArchiveClassesAtExit=" + archive);                              // AppCDS dinámico [13]
            assertThat(archive).exists();
            String withAppCds = run(dir, "-XX:SharedArchiveFile=" + archive, "-Xlog:class+load=info");
            assertThat(withAppCds).contains("plugin.App source: shared objects file (top)").contains("listo");
        }
    }
}
