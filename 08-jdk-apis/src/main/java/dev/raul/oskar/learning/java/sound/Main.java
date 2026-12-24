package dev.raul.oskar.learning.java.sound;

import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.midi.MidiSystem;

/** Recorrido de la lección {@code sound}: una melodía escrita en texto que acaba en WAV y en MIDI. */
public final class Main {

    private Main() {
    }

    /** Con {@code --play} además se oye. Si no, solo se escriben los archivos en un directorio temporal. */
    public static void main(String[] args) throws Exception {
        Melody melody = Melody.parse("E4 E4 F4 G4 G4 F4 E4 D4 C4 C4 D4 E4 E4:1.5 D4:0.5 D4:2", 160);
        double[] samples = melody.render(Waves.TRIANGLE);
        Path wav = Files.createTempFile("melodia", ".wav");
        Path midi = Files.createTempFile("melodia", ".mid");
        try {
            WavFiles.write(samples, wav);
            MidiSystem.write(melody.toMidi(0), 0, midi.toFile());
            System.out.printf("%d notas, %.1f s%n", melody.notes().size(), samples.length / 44_100.0);
            System.out.println("WAV: " + Files.size(wav) + " bytes; MIDI: " + Files.size(midi) + " bytes");
            System.out.println("La primera nota suena a " + Math.round(melody.notes().getFirst().frequency()) + " Hz");
            if (args.length > 0 && args[0].equals("--play")) {
                System.out.println("Salidas: " + Speaker.mixers());
                Speaker.play(samples);
                Speaker.play(melody.toMidi(0));
            }
        } finally {
            Files.delete(wav);
            Files.delete(midi);
        }
    }
}
