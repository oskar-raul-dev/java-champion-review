package dev.raul.oskar.learning.java.sound;

import java.util.Arrays;
import java.util.List;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;

/** Lo que necesita un altavoz. Las pruebas no lo usan: un servidor no tiene tarjeta de sonido. */
public final class Speaker {

    private Speaker() {
    }

    public static List<String> mixers() {
        return Arrays.stream(AudioSystem.getMixerInfo()).map(Mixer.Info::getName).toList();
    }

    /** {@link SourceDataLine} recibe el sonido por trozos y {@code write} bloquea si el buffer está lleno. */
    public static void play(double[] samples) throws LineUnavailableException {
        byte[] pcm = WavFiles.toPcm(samples);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(WavFiles.CD_MONO)) {
            line.open(WavFiles.CD_MONO);
            line.start();
            line.write(pcm, 0, pcm.length);
            line.drain(); // espera a que suene lo que queda; sin esto, close corta el final
        }
    }

    /** El sintetizador del JDK toca las instrucciones con su propio banco de sonidos. */
    public static void play(Sequence sequence) throws Exception {
        try (Sequencer sequencer = MidiSystem.getSequencer()) {
            sequencer.open();
            sequencer.setSequence(sequence);
            sequencer.start();
            Thread.sleep(sequence.getMicrosecondLength() / 1_000 + 500);
        }
    }
}
