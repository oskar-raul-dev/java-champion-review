package dev.raul.oskar.learning.java.sound;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SoundTest {

    private static final float RATE = 44_100;

    @Nested
    class Samples {

        @Test
        void aSineHasOnlyItsFrequency() {
            double[] a4 = Waves.SINE.generate(440, 1, RATE);
            assertThat(a4).hasSize(44_100);
            assertThat(Waves.strength(a4, 440, RATE)).isCloseTo(1, within(0.01));
            assertThat(Waves.strength(a4, 880, RATE)).isLessThan(0.01);
        }

        @Test
        void theTimbreIsInTheHarmonics() {
            double[] square = Waves.SQUARE.generate(441, 1, RATE); // 441: cien muestras justas por vuelta
            assertThat(Waves.strength(square, 441, RATE)).isCloseTo(4 / Math.PI, within(0.02));
            assertThat(Waves.strength(square, 882, RATE)).isLessThan(0.02); // solo tiene los impares
            assertThat(Waves.strength(square, 1323, RATE)).isCloseTo(4 / Math.PI / 3, within(0.02));
            double[] saw = Waves.SAW.generate(441, 1, RATE);
            assertThat(Waves.strength(saw, 882, RATE)).isGreaterThan(0.2); // la sierra los tiene todos
        }

        @Test
        void aToneAboveHalfTheRateBecomesAnother() {
            double[] impossible = Waves.SINE.generate(30_000, 1, RATE);
            // 44,100 - 30,000: con esas muestras, nadie puede distinguirlos (Nyquist)
            assertThat(Waves.strength(impossible, 14_100, RATE)).isCloseTo(1, within(0.01));
        }

        @Test
        void fadingAvoidsTheClickAndMixingAvoidsClipping() {
            double[] cut = Waves.SQUARE.generate(440, 0.1, RATE);
            assertThat(Math.abs(cut[0])).isEqualTo(1); // de 0 a 1 de golpe: chasquido
            assertThat(Waves.fade(cut, 441)[0]).isZero();
            double[] chord = Waves.mix(cut, cut, cut);
            assertThat(Arrays.stream(chord).map(Math::abs).max().orElseThrow()).isLessThanOrEqualTo(1 + 1e-9);
        }

        @Test
        void aPeakIsLimitedInsteadOfTurningAround() {
            ByteBuffer pcm = ByteBuffer.wrap(WavFiles.toPcm(new double[] {1.5, -1.5})).order(ByteOrder.LITTLE_ENDIAN);
            assertThat(pcm.getShort()).isEqualTo(Short.MAX_VALUE);
            assertThat(pcm.getShort()).isEqualTo((short) -Short.MAX_VALUE);
            assertThat((short) Math.round(1.5 * Short.MAX_VALUE)).isNegative(); // lo que pasaría sin el tope
        }
    }

    @Nested
    class Wav {

        @TempDir
        private Path directory;

        @Test
        void aWavIsAHeaderAndTheNumbers() throws Exception {
            Path file = directory.resolve("la.wav");
            WavFiles.write(Waves.SINE.generate(440, 0.5, RATE), file);
            byte[] bytes = Files.readAllBytes(file);
            assertThat(bytes).hasSize(44 + 22_050 * 2);
            assertThat(new String(bytes, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("RIFF");
            assertThat(new String(bytes, 8, 4, StandardCharsets.US_ASCII)).isEqualTo("WAVE");
            assertThat(ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt(24)).isEqualTo(44_100);
        }

        @Test
        void writingAndReadingKeepsTheTone() throws Exception {
            Path file = directory.resolve("la.wav");
            WavFiles.write(Waves.SINE.generate(440, 0.5, RATE), file);
            double[] back = WavFiles.read(file);
            assertThat(back).hasSize(22_050);
            assertThat(Waves.strength(back, 440, RATE)).isCloseTo(1, within(0.01));
        }

        @Test
        void eightBitsAddNoise() throws Exception {
            double[] tone = Waves.SINE.generate(440, 0.5, RATE);
            AudioFormat eightBits = new AudioFormat(RATE, 8, 1, true, false);
            try (AudioInputStream converted = AudioSystem.getAudioInputStream(eightBits, WavFiles.stream(tone))) {
                byte[] pcm = converted.readAllBytes();
                assertThat(pcm).hasSize(tone.length); // la mitad de tamaño
                double worst = 0;
                for (int i = 0; i < pcm.length; i++) {
                    worst = Math.max(worst, Math.abs(pcm[i] / 128.0 - tone[i]));
                }
                assertThat(worst).isBetween(1 / 512.0, 1 / 60.0); // 256 escalones en lugar de 65,536
            }
        }

        @Test
        void anUnknownFormatIsAnError() throws Exception {
            Path file = Files.writeString(directory.resolve("cancion.mp3"), "ID3 no soy un wav");
            assertThatThrownBy(() -> WavFiles.read(file)).isInstanceOf(UnsupportedAudioFileException.class);
        }
    }

    @Nested
    class Music {

        @Test
        void textBecomesNotes() {
            Melody melody = Melody.parse("A4 A5 C4:2 C#4 - B3:0.5", 120);
            assertThat(melody.notes()).extracting(Melody.Note::pitch).containsExactly(69, 81, 60, 61, -1, 59);
            assertThat(melody.notes()).extracting(Melody.Note::beats).containsExactly(1.0, 1.0, 2.0, 1.0, 1.0, 0.5);
            assertThat(melody.notes().get(0).frequency()).isEqualTo(440);
            assertThat(melody.notes().get(1).frequency()).isEqualTo(880); // una octava, el doble
            assertThat(melody.notes().get(2).frequency()).isCloseTo(261.63, within(0.01));
            assertThatThrownBy(() -> Melody.parse("H4", 120)).hasMessageContaining("H4");
        }

        @Test
        void theRenderedMelodyPlaysEachNoteInItsPlace() {
            double[] samples = Melody.parse("A4 - A5", 60).render(Waves.SINE); // un segundo por pulso
            assertThat(samples).hasSize(3 * 44_100);
            double[] first = Arrays.copyOfRange(samples, 0, 44_100);
            double[] rest = Arrays.copyOfRange(samples, 44_100, 88_200);
            double[] last = Arrays.copyOfRange(samples, 88_200, 132_300);
            assertThat(Waves.strength(first, 440, RATE)).isGreaterThan(0.9);
            assertThat(rest).containsOnly(0);
            assertThat(Waves.strength(last, 880, RATE)).isGreaterThan(0.9);
        }

        @Test
        void midiStoresInstructionsNotSound(@TempDir Path directory) throws Exception {
            Melody melody = Melody.parse("C4 E4 G4:2", 120);
            Path midi = directory.resolve("acorde.mid");
            Path wav = directory.resolve("acorde.wav");
            MidiSystem.write(melody.toMidi(0), 0, midi.toFile());
            WavFiles.write(melody.render(Waves.SINE), wav);
            assertThat(Files.size(midi) * 1_000).isLessThan(Files.size(wav));

            Sequence read = MidiSystem.getSequence(midi.toFile());
            assertThat(read.getMicrosecondLength()).isEqualTo(2_000_000); // 4 pulsos a 120 por minuto
            assertThat(read.getTracks()[0].size()).isEqualTo(3 * 2 + 2 + 1); // notas, tempo, instrumento y fin de pista
        }

        @Test
        void everyKeyThatGoesDownComesUp() throws Exception {
            Track track = Melody.parse("C4 E4 - G4:2", 90).toMidi(40).getTracks()[0];
            int balance = 0;
            for (int i = 0; i < track.size(); i++) {
                if (track.get(i).getMessage() instanceof ShortMessage message) {
                    balance += switch (message.getCommand()) {
                        case ShortMessage.NOTE_ON -> 1;
                        case ShortMessage.NOTE_OFF -> -1;
                        default -> 0;
                    };
                }
            }
            assertThat(balance).isZero(); // si no, una nota se queda sonando
        }

        @Test
        void aSequencerWithoutASynthesizerNeedsNoSoundCard() throws Exception {
            try (Sequencer sequencer = MidiSystem.getSequencer(false)) { // false: sin conectarlo a un altavoz
                sequencer.open();
                sequencer.setSequence(Melody.parse("C4 E4", 120).toMidi(0));
                assertThat(sequencer.getTempoInBPM()).isCloseTo(120, within(0.1f));
                sequencer.setTempoFactor(2); // más rápido sin cambiar el tono, porque no hay sonido que estirar
                assertThat(sequencer.getMicrosecondLength()).isEqualTo(1_000_000);
            }
        }
    }
}
