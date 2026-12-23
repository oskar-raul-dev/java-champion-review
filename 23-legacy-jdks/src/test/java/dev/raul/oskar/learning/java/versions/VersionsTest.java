package dev.raul.oskar.learning.java.versions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import dev.raul.oskar.learning.java.versions.Migration.Outcome;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Cada caso compila y corre un programa en una JDK de SDKMAN. Si una JDK no está instalada, sus casos se saltan
 * ({@code assumeTrue}). La matriz completa tarda unos segundos: cada celda es un {@code javac} y un {@code java}.
 */
@Timeout(300)
class VersionsTest {

    private static Jdks.Jdk jdk(int feature) {
        var found = Jdks.find(feature);
        assumeTrue(found.isPresent(), "falta la JDK " + feature + " de SDKMAN");
        return found.get();
    }

    private static Migration.Result run(int feature, String probe) {
        return Migration.run(jdk(feature), probe, Probes.SOURCES.get(probe));
    }

    @Nested
    class EightToEleven {

        @Test
        void jaxbLeftTheJdkInEleven() {
            assertThat(run(8, "Jaxb").output()).contains("0102");
            Migration.Result eleven = run(11, "Jaxb");
            assertThat(eleven.outcome()).isEqualTo(Outcome.COMPILE_ERROR);
            assertThat(eleven.output()).contains("package javax.xml.bind does not exist");
        }

        @Test
        void internalApisLikeSunMiscBase64AreGone() {
            assertThat(run(8, "Base64Old").outcome()).isEqualTo(Outcome.OK);
            assertThat(run(11, "Base64Old").outcome()).isEqualTo(Outcome.COMPILE_ERROR);
        }

        @Test
        void deepReflectionWarnsInEleven() {
            assertThat(run(8, "DeepReflection").output()).contains("abierto");
            Migration.Result eleven = run(11, "DeepReflection");
            assertThat(eleven.outcome()).isEqualTo(Outcome.WARNS);
            assertThat(eleven.output()).contains("An illegal reflective access operation has occurred");
        }
    }

    @Nested
    class ElevenToSeventeen {

        @Test
        void deepReflectionFailsSinceStrongEncapsulation() {
            Migration.Result seventeen = run(17, "DeepReflection");
            assertThat(seventeen.outcome()).isEqualTo(Outcome.RUNTIME_ERROR);
            assertThat(seventeen.output()).contains("InaccessibleObjectException");
        }

        @Test
        void nashornDisappearsSilently() {
            assertThat(run(11, "Nashorn").output()).contains("Nashorn engine is planned to be removed").contains("2");
            Migration.Result seventeen = run(17, "Nashorn");
            assertThat(seventeen.outcome()).isEqualTo(Outcome.OK);       // compila y corre...
            assertThat(seventeen.output()).contains("sin nashorn");        // ...pero el motor ya no existe: getEngineByName da null
        }

        @Test
        void theSecurityManagerIsTerminallyDeprecatedIn17() {
            Migration.Result seventeen = run(17, "SecMgr");
            assertThat(seventeen.outcome()).isEqualTo(Outcome.WARNS);
            assertThat(seventeen.output()).contains("A terminally deprecated method in java.lang.System has been called");
        }
    }

    @Nested
    class SeventeenToTwentyFive {

        @Test
        void threadStopThrowsSince20() {
            assertThat(run(17, "ThreadStop").output()).contains("detenido");
            Migration.Result twentyOne = run(21, "ThreadStop");
            assertThat(twentyOne.outcome()).isEqualTo(Outcome.RUNTIME_ERROR);
            assertThat(twentyOne.output()).contains("java.lang.UnsupportedOperationException");
        }

        @Test
        void theSecurityManagerCannotBeEnabledIn21NorSupportedIn25() {
            assertThat(run(21, "SecMgr").output()).contains("The Security Manager is deprecated and will be removed");
            assertThat(run(25, "SecMgr").output()).contains("Setting a Security Manager is not supported");
        }
    }

    @Nested
    class Tools {

        /** Compila un probe con el javac de la JDK 8 en un directorio, para analizarlo con las herramientas de 21. */
        private static Path compiledWithJava8(String probe, Path dir) throws IOException {
            Path src = Files.writeString(dir.resolve(probe + ".java"), Probes.SOURCES.get(probe));
            Migration.exec(List.of(jdk(8).bin("javac").toString(), "-nowarn", "-d", dir.toString(), src.toString()));
            assertThat(dir.resolve(probe + ".class")).exists();
            return dir;
        }

        @Test
        void jdepsFindsRemovedInternalApis(@TempDir Path dir) throws IOException {
            String report = Migration.jdkInternals(jdk(21), compiledWithJava8("Base64Old", dir));
            assertThat(report).contains("sun.misc.BASE64Encoder").contains("JDK removed internal API");
        }

        @Test
        void jdeprscanFindsApisDeprecatedForRemoval(@TempDir Path dir) throws IOException {
            String report = Migration.deprecatedForRemoval(jdk(21), compiledWithJava8("ThreadStop", dir), 21);
            assertThat(report).contains("java/lang/Thread::stop()V").contains("forRemoval=true");
        }

        @Test
        void theWholeMatrixMatchesTheGuide() {
            List<Jdks.Jdk> all = Jdks.LTS.stream().map(VersionsTest::jdk).toList();
            Map<String, Map<Integer, Outcome>> m = Migration.matrix(all);
            assertThat(m.get("Jaxb")).containsEntry(8, Outcome.OK).containsEntry(11, Outcome.COMPILE_ERROR);
            assertThat(m.get("ThreadStop")).containsEntry(17, Outcome.OK).containsEntry(21, Outcome.RUNTIME_ERROR);
            assertThat(m.get("SecMgr")).containsEntry(11, Outcome.OK).containsEntry(17, Outcome.WARNS)
                    .containsEntry(25, Outcome.RUNTIME_ERROR);
        }
    }

    @Nested
    class ReleaseModel {

        @ParameterizedTest
        @CsvSource({"8, true", "11, true", "17, true", "21, true", "25, true", "29, true", "22, false", "23, false", "27, false"})
        void ltsEveryTwoYearsSince17(int feature, boolean lts) {
            assertThat(Releases.isLts(feature)).isEqualTo(lts);
        }

        @Test
        void twoReleasesPerYear() {
            assertThat(Releases.releaseYear(21)).isEqualTo(2023);
            assertThat(Releases.releaseYear(25)).isEqualTo(2025);
        }
    }
}
