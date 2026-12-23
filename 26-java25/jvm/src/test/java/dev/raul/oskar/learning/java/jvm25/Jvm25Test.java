package dev.raul.oskar.learning.java.jvm25;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.spi.ToolProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** La JVM de JDK 25 mirada desde JVMs hijas (esta sección corre siempre con la JDK 25). */
class Jvm25Test {

    static Path bin(String tool) {
        return Path.of(System.getProperty("java.home"), "bin", tool);
    }

    static String java(Path dir, String... args) throws Exception {
        List<String> cmd = new ArrayList<>(List.of(bin("java").toString()));
        cmd.addAll(List.of(args));
        Process p = new ProcessBuilder(cmd).directory(dir.toFile()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(p.waitFor(120, TimeUnit.SECONDS)).isTrue();
        return out;
    }

    static final String CLASSES = Path.of("target/classes").toAbsolutePath().toString();

    @Test
    void thisIsJdk25() {
        assertThat(Runtime.version().feature()).isEqualTo(25);
    }

    @Nested
    class CompactObjectHeaders {

        @Test
        void theHeaderShrinksFrom12To8Bytes(@TempDir Path tmp) throws Exception {
            String normal = java(tmp, "-cp", CLASSES, ObjectSizes.class.getName());
            String compact = java(tmp, "-XX:+UseCompactObjectHeaders", "-cp", CLASSES, ObjectSizes.class.getName());
            assertThat(normal).contains("Object: 16 bytes", "Small: 16 bytes", "Wide: 24 bytes");
            assertThat(compact).contains("Object: 8 bytes", "Small: 16 bytes", "Wide: 16 bytes"); // 8+4 se redondea a 16
        }
    }

    @Nested
    class AotCache {

        @Test
        void aTrainingRunCreatesTheCacheAndTheNextRunLoadsFromIt(@TempDir Path tmp) throws Exception {
            String jar = tmp.resolve("app.jar").toString(); // como CDS, la caché AOT solo toma clases de JARs
            assertThat(ToolProvider.findFirst("jar").orElseThrow().run(System.out, System.err, "--create", "--file", jar,
                    "-C", CLASSES, "dev/raul/oskar/learning/java/jvm25/AotDemo.class")).isZero();
            String training = java(tmp, "-XX:AOTCacheOutput=app.aot", "-cp", jar, AotDemo.class.getName()); // JEP 514 [25]
            assertThat(training).contains("listo con 1000 productos").contains("AOTCache creation is complete: app.aot");
            String cached = java(tmp, "-XX:AOTCache=app.aot", "-Xlog:class+load=info", "-cp", jar, AotDemo.class.getName());
            assertThat(cached).contains("AotDemo source: shared objects file").contains("listo con 1000 productos");
            String required = java(tmp, "-XX:AOTMode=on", "-XX:AOTCache=no-existe.aot", "-cp", jar, AotDemo.class.getName());
            assertThat(required).contains("An error has occurred while processing the AOT cache"); // con on, es obligatoria
        }
    }

    @Nested
    class GarbageCollectors {

        @Test
        void zgcIsOnlyGenerationalAndShenandoahGainedAGenerationalMode(@TempDir Path tmp) throws Exception {
            assertThat(java(tmp, "-XX:+UseZGC", "-XX:-ZGenerational", "-version"))
                    .contains("Ignoring option ZGenerational; support was removed in 24.0");        // JEP 490
            assertThat(java(tmp, "-XX:+UseShenandoahGC", "-XX:ShenandoahGCMode=generational", "-Xlog:gc+init", "-version"))
                    .contains("Mode: Generational");                                                 // JEP 521 [25]
        }
    }

    @Nested
    class Jfr {

        @Test
        void methodTimingWithoutTouchingTheCode(@TempDir Path tmp) throws Exception {
            String run = java(tmp, "-XX:StartFlightRecording:method-timing=" + AotDemo.class.getName() + "::main,filename=t.jfr",
                    "-cp", CLASSES, AotDemo.class.getName());
            assertThat(run).contains("listo con 1000 productos");
            Process view = new ProcessBuilder(bin("jfr").toString(), "view", "method-timing", tmp.resolve("t.jfr").toString())
                    .redirectErrorStream(true).start();
            String table = new String(view.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(view.waitFor(60, TimeUnit.SECONDS)).isTrue();
            assertThat(table).contains("Method Timing").containsPattern("AotDemo\\.main\\(String\\[\\]\\)\\s+1\\s"); // JEP 520
        }
    }

    @Nested
    class WhatGotClosed {

        @Test
        void unsafeMemoryAccessWarnsAndCanBeDenied(@TempDir Path tmp) throws Exception {
            assertThat(java(tmp, "-cp", CLASSES, UnsafeMemory.class.getName()))
                    .contains("WARNING: A terminally deprecated method in sun.misc.Unsafe has been called") // JEP 498 [24]
                    .contains("leído fuera del heap: 42");
            assertThat(java(tmp, "--sun-misc-unsafe-memory-access=deny", "-cp", CLASSES, UnsafeMemory.class.getName()))
                    .contains("Unsafe rechazado: java.lang.UnsupportedOperationException: allocateMemory");
        }

        @Test
        @SuppressWarnings("removal") // a propósito: la API sigue ahí, pero ya no hace nada útil
        void theSecurityManagerCannotBeEnabled() {
            assertThatThrownBy(() -> System.setSecurityManager(new SecurityManager()))
                    .isInstanceOf(UnsupportedOperationException.class);                                // JEP 486 [24]
        }
    }
}
