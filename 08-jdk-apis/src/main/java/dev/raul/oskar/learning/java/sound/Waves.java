package dev.raul.oskar.learning.java.sound;

import java.util.function.DoubleUnaryOperator;

/** Ondas como números: una muestra es la posición del altavoz, de -1 a 1, miles de veces por segundo. */
public enum Waves {

    SINE(phase -> Math.sin(2 * Math.PI * phase)),
    SQUARE(phase -> phase < 0.5 ? 1 : -1),
    SAW(phase -> 2 * phase - 1),
    TRIANGLE(phase -> 1 - 4 * Math.abs(phase - 0.5));

    private final DoubleUnaryOperator shape;

    Waves(DoubleUnaryOperator shape) {
        this.shape = shape;
    }

    /** {@code phase} va de 0 a 1 en cada vuelta; la forma de esa vuelta es el timbre. */
    public double[] generate(double frequency, double seconds, float sampleRate) {
        double[] samples = new double[(int) Math.round(seconds * sampleRate)];
        for (int i = 0; i < samples.length; i++) {
            double cycles = i * frequency / sampleRate;
            samples[i] = shape.applyAsDouble(cycles - Math.floor(cycles));
        }
        return samples;
    }

    /** Sube y baja el volumen en los extremos: cortar una onda en seco se oye como un chasquido. */
    public static double[] fade(double[] samples, int length) {
        double[] result = samples.clone();
        int ramp = Math.min(length, samples.length / 2);
        for (int i = 0; i < ramp; i++) {
            double volume = (double) i / ramp;
            result[i] *= volume;
            result[result.length - 1 - i] *= volume;
        }
        return result;
    }

    /** Sonar a la vez es sumar; se divide entre cuántas son para no pasar de 1. */
    public static double[] mix(double[]... voices) {
        int length = 0;
        for (double[] voice : voices) {
            length = Math.max(length, voice.length);
        }
        double[] result = new double[length];
        for (double[] voice : voices) {
            for (int i = 0; i < voice.length; i++) {
                result[i] += voice[i] / voices.length;
            }
        }
        return result;
    }

    /** Cuánto hay de una frecuencia en el sonido (algoritmo de Goertzel): una transformada de Fourier de un solo punto. */
    public static double strength(double[] samples, double frequency, float sampleRate) {
        double coefficient = 2 * Math.cos(2 * Math.PI * frequency / sampleRate);
        double previous = 0;
        double beforeThat = 0;
        for (double sample : samples) {
            double current = sample + coefficient * previous - beforeThat;
            beforeThat = previous;
            previous = current;
        }
        double power = previous * previous + beforeThat * beforeThat - coefficient * previous * beforeThat;
        return 2 * Math.sqrt(Math.max(0, power)) / samples.length; // 1 para un seno puro de amplitud 1
    }
}
