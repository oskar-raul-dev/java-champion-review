package dev.raul.oskar.learning.java.strings;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Cada trampa de la lección {@code strings}, demostrada con una prueba.
 */
class StringsTest {

    @Nested
    class Pool {

        @Test
        void literalsShareTheSameInstance() {
            assertThat(StringPool.literalsShareInstance()).isTrue();
        }

        @Test
        void newStringAlwaysCreatesAnotherObject() {
            assertThat(StringPool.newStringIsDistinct()).isTrue();
        }

        @Test
        void constantConcatenationIsFoldedByJavac() {
            // javap -c muestra un solo ldc "java": la suma no existe en el bytecode.
            assertThat(StringPool.constantConcatenationIsFolded()).isTrue();
        }

        @Test
        void runtimeConcatenationIsOutsideThePoolUntilInterned() {
            assertThat(StringPool.runtimeConcatenationIsNotPooled("ja")).isTrue();
            assertThat(StringPool.internReturnsCanonical("ja")).isTrue();
        }

        @Test
        void equalsComparesContentNotIdentity() {
            String runtime = String.valueOf(new char[] {'j', 'a', 'v', 'a'});
            assertThat(runtime).isEqualTo("java").isNotSameAs("java");
        }
    }

    @Nested
    class Concatenating {

        private final List<String> parts = List.of("MXN", "USD", "EUR");

        @Test
        void allStrategiesProduceTheSameText() {
            assertThat(Concatenation.joinNaive(parts, ", "))
                    .isEqualTo(Concatenation.joinWithBuilder(parts, ", "))
                    .isEqualTo(Concatenation.joinIdiomatic(parts, ", "))
                    .isEqualTo(Concatenation.joinStream(parts, ", "))
                    .isEqualTo("MXN, USD, EUR");
        }

        @Test
        void joinerAddsPrefixSuffixAndEmptyValue() {
            assertThat(Concatenation.joinWithJoiner(parts, ", ")).isEqualTo("[MXN, USD, EUR]");
            assertThat(Concatenation.joinWithJoiner(List.of(), ", ")).isEqualTo("(vacío)");
        }

        @Test
        void emptyAndSingleElementLists() {
            assertThat(Concatenation.joinWithBuilder(List.of(), ",")).isEmpty();
            assertThat(Concatenation.joinNaive(List.of("solo"), ",")).isEqualTo("solo");
        }

        @Test
        void builderHandlesManyPartsInLinearTime() {
            // 20 000 partes: con += serían ~400 MB de copias; con el builder es inmediato.
            List<String> many = Collections.nCopies(20_000, "x");
            assertThat(Concatenation.joinWithBuilder(many, "")).hasSize(20_000);
        }
    }

    @Nested
    class ModernApi {

        @Test
        void stripRemovesUnicodeSpacesThatTrimKeeps() {
            assertThat(ModernStringApi.trimVersusStrip("\u2003x\u2003")).containsExactly("\u2003x\u2003", "x");
        }

        @Test
        void neitherTrimNorStripRemovesNbsp() {
            assertThat(ModernStringApi.trimVersusStrip("\u00A0x")).containsOnly("\u00A0x");
        }

        @Test
        void blankIsNotTheSameAsEmpty() {
            assertThat(ModernStringApi.isBlank(" \t\u2003")).isTrue();
            assertThat(" ".isEmpty()).isFalse();
        }

        @Test
        void linesSplitsOnEveryLineTerminator() {
            assertThat(ModernStringApi.lines("a\nb\r\nc\rd\n")).containsExactly("a", "b", "c", "d");
        }

        @Test
        void textBlockStripsCommonIndentation() {
            assertThat(ModernStringApi.receipt("ORD-00000042", "Ana", "1250.00"))
                    .isEqualTo("Pedido: ORD-00000042\nCliente: Ana\nTotal: 1250.00 MXN\n");
        }

        @Test
        void indentAddsSpacesAndNormalizesLineEndings() {
            assertThat(ModernStringApi.indent("a\r\nb", 2)).isEqualTo("  a\n  b\n");
            assertThat(ModernStringApi.indent("    a", -2)).isEqualTo("  a\n");
        }

        @Test
        void repeatAndTransform() {
            assertThat(ModernStringApi.rule("-", 3)).isEqualTo("+---+");
            assertThat(ModernStringApi.rule("-", 0)).isEqualTo("++");
        }
    }

    @Nested
    class Regex {

        @ParameterizedTest
        @ValueSource(strings = {"ELE-0042", "HOG-9999", "ABC-0000"})
        void validSkus(String sku) {
            assertThat(Regexes.isSku(sku)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {"ele-0042", "ELE-042", "ELEC-0042", "ELE-00420", " ELE-0042", ""})
        void invalidSkus(String sku) {
            assertThat(Regexes.isSku(sku)).isFalse();
        }

        @Test
        void matchesNeedsTheWholeTextFindDoesNot() {
            assertThat(Regexes.matchesVersusFind("sku: ELE-0042")).containsExactly(false, true);
        }

        @Test
        void namedGroupExtractsTheOrderNumber() {
            assertThat(Regexes.orderNumber("pago de ORD-00000042 rechazado")).contains(42L);
            assertThat(Regexes.orderNumber("ORD-42")).isEqualTo(Optional.empty());
        }

        @Test
        void greedyEatsAsMuchAsItCanLazyAsLittle() {
            assertThat(Regexes.greedyVersusLazy("<a><b>")).containsExactly("X", "XX");
        }

        @Test
        void possessiveNeverGivesBack() {
            assertThat(Regexes.greedyVersusPossessive("aaa")).containsExactly(true, false);
        }

        @Test
        void splitTraps() {
            assertThat(Regexes.splitTraps()).containsExactly(
                    List.of("a", "b"),            // quita las vacías del final
                    List.of("a", "b", "", ""),    // límite negativo: las conserva
                    List.of("", "a"),             // la vacía del inicio se queda
                    List.of(),                    // "." es "cualquier carácter": todo es separador
                    List.of("1", "5"));           // Pattern.quote lo vuelve literal
        }
    }

    @Nested
    class Unicode {

        @Test
        void stripAccentsWithNfd() {
            assertThat(UnicodeText.stripAccents("Canción de José Pérez, pingüino")).isEqualTo("Cancion de Jose Perez, pinguino");
        }

        @Test
        void normalizeNameJoinsDecomposedAccentsAndNbsp() {
            String raw = "  Jose\u0301\u00A0\u00A0Pe\u0301rez \t";
            assertThat(raw).isNotEqualTo("José Pérez");
            assertThat(UnicodeText.normalizeName(raw)).isEqualTo("José Pérez");
        }

        @Test
        void asciiSpaceClassDoesNotMatchNbsp() {
            assertThat(UnicodeText.nbspMatchesSpace()).containsExactly(false, true);
        }

        @Test
        void turkishLocaleHasADotlessI() {
            assertThat(UnicodeText.lowerCaseByLocale("TITLE")).containsExactly("title", "tıtle");
        }

        @Test
        void emojiOutsideTheBmpIsTwoChars() {
            assertThat(UnicodeText.lengthVersusCodePoints("👍")).containsExactly(2L, 1L);
            assertThat(UnicodeText.lengthVersusCodePoints("e\u0301")).containsExactly(2L, 2L); // dos code points
        }

        @Test
        void wordsAreUnicodeLetterRuns() {
            assertThat(UnicodeText.words("¡Excelente café! 10/10, llegó rápido."))
                    .containsExactly("excelente", "cafe", "llego", "rapido");
        }
    }
}
