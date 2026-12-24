package dev.raul.oskar.learning.java.sound;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.nio.file.Path;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

/** De muestras a WAV y vuelta. Un WAV es un encabezado de 44 bytes y los números tal cual. */
public final class WavFiles {

    /** Calidad de CD en un canal: 44,100 muestras por segundo, de 16 bits con signo y byte bajo primero. */
    public static final AudioFormat CD_MONO = new AudioFormat(44_100, 16, 1, true, false);

    private WavFiles() {
    }

    public static byte[] toPcm(double[] samples) {
        ByteBuffer buffer = ByteBuffer.allocate(samples.length * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (double sample : samples) {
            double limited = Math.clamp(sample, -1, 1); // [21]; sin esto, un pico daría la vuelta a negativo
            buffer.putShort((short) Math.round(limited * Short.MAX_VALUE));
        }
        return buffer.array();
    }

    public static AudioInputStream stream(double[] samples) {
        byte[] pcm = toPcm(samples);
        return new AudioInputStream(new ByteArrayInputStream(pcm), CD_MONO, samples.length); // el largo va en tramas
    }

    public static void write(double[] samples, Path file) throws IOException {
        try (AudioInputStream stream = stream(samples)) {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, file.toFile());
        }
    }

    /** Lee cualquier audio que el JDK sepa convertir a {@link #CD_MONO} (WAV, AIFF y AU; MP3 no). */
    public static double[] read(Path file) throws IOException, UnsupportedAudioFileException {
        try (AudioInputStream original = AudioSystem.getAudioInputStream(file.toFile());
                AudioInputStream converted = AudioSystem.getAudioInputStream(CD_MONO, original)) {
            ShortBuffer pcm = ByteBuffer.wrap(converted.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
            double[] samples = new double[pcm.remaining()];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = pcm.get(i) / (double) Short.MAX_VALUE;
            }
            return samples;
        }
    }
}
