package dev.raul.oskar.learning.java.sound;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

/** Una melodía escrita como {@code "C4 E4 G4:2 -"}: nota, octava y pulsos; el guion es un silencio. */
public record Melody(List<Note> notes, int beatsPerMinute) {

    /** {@code pitch} es el número de MIDI (La4 = 69), o -1 si es un silencio. */
    public record Note(int pitch, double beats) {

        /** Cada octava dobla la frecuencia y tiene 12 semitonos iguales. */
        public double frequency() {
            return 440 * Math.pow(2, (pitch - 69) / 12.0);
        }

        public boolean isRest() {
            return pitch < 0;
        }
    }

    private static final Pattern TOKEN = Pattern.compile("(?:([A-G])(#?)([0-8])|-)(?::(\\d+(?:\\.\\d+)?))?");
    private static final String SEMITONES = "C D EF G A B"; // la posición de cada letra es su semitono
    private static final int TICKS_PER_BEAT = 480;
    private static final int TEMPO = 0x51;

    public Melody {
        notes = List.copyOf(notes);
    }

    public static Melody parse(String text, int beatsPerMinute) {
        List<Note> notes = new ArrayList<>();
        for (String token : text.strip().split("\\s+")) {
            Matcher matcher = TOKEN.matcher(token);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Nota desconocida: " + token);
            }
            double beats = matcher.group(4) == null ? 1 : Double.parseDouble(matcher.group(4));
            int pitch = matcher.group(1) == null ? -1
                    : 12 * (Integer.parseInt(matcher.group(3)) + 1) + SEMITONES.indexOf(matcher.group(1))
                            + matcher.group(2).length();
            notes.add(new Note(pitch, beats));
        }
        return new Melody(notes, beatsPerMinute);
    }

    /** El sonido en sí: las muestras de cada nota, una detrás de otra. */
    public double[] render(Waves wave) {
        float rate = WavFiles.CD_MONO.getSampleRate();
        double[] result = new double[0];
        for (Note note : notes) {
            double seconds = note.beats() * 60 / beatsPerMinute;
            double[] samples = note.isRest() ? new double[(int) Math.round(seconds * rate)]
                    : Waves.fade(wave.generate(note.frequency(), seconds, rate), (int) (rate / 100)); // 10 ms
            int start = result.length;
            result = Arrays.copyOf(result, start + samples.length);
            System.arraycopy(samples, 0, result, start, samples.length);
        }
        return result;
    }

    /** MIDI no guarda sonido, sino instrucciones: "baja esta tecla ahora, suéltala después". */
    public Sequence toMidi(int instrument) throws InvalidMidiDataException {
        Sequence sequence = new Sequence(Sequence.PPQ, TICKS_PER_BEAT);
        Track track = sequence.createTrack();
        int microsPerBeat = 60_000_000 / beatsPerMinute;
        track.add(new MidiEvent(new MetaMessage(TEMPO, new byte[] {(byte) (microsPerBeat >> 16),
                (byte) (microsPerBeat >> 8), (byte) microsPerBeat}, 3), 0));
        track.add(new MidiEvent(new ShortMessage(ShortMessage.PROGRAM_CHANGE, 0, instrument, 0), 0));
        long tick = 0;
        for (Note note : notes) {
            long end = tick + Math.round(note.beats() * TICKS_PER_BEAT);
            if (!note.isRest()) {
                track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_ON, 0, note.pitch(), 90), tick));
                track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, 0, note.pitch(), 0), end));
            }
            tick = end;
        }
        return sequence;
    }
}
