package dev.raul.oskar.learning.java.imaging;

import java.awt.image.BufferedImage;

/** Una imagen en caracteres: cada uno resume una celda por su luminosidad. */
public final class AsciiArt {

    private static final String RAMP = " .:-=+*#%@"; // de oscuro a claro, para una terminal de fondo negro

    private AsciiArt() {
    }

    public static String render(BufferedImage image, int columns) {
        double cell = (double) image.getWidth() / columns;
        int rows = Math.max(1, (int) Math.round(image.getHeight() / (cell * 2))); // un carácter es el doble de alto
        StringBuilder text = new StringBuilder();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                double light = average(image, (int) (column * cell), (int) (row * cell * 2),
                        (int) Math.ceil(cell), (int) Math.ceil(cell * 2));
                text.append(RAMP.charAt((int) Math.round(light / 255 * (RAMP.length() - 1))));
            }
            text.append('\n');
        }
        return text.toString();
    }

    private static double average(BufferedImage image, int left, int top, int width, int height) {
        double sum = 0;
        int count = 0;
        for (int y = top; y < Math.min(top + height, image.getHeight()); y++) {
            for (int x = left; x < Math.min(left + width, image.getWidth()); x++) {
                sum += luminance(image.getRGB(x, y));
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    /** El ojo ve más claro el verde que el azul: el promedio simple de los tres canales engaña (Rec. 601). */
    static double luminance(int argb) {
        double alpha = (argb >>> 24) / 255.0;
        return alpha * (0.299 * (argb >> 16 & 0xFF) + 0.587 * (argb >> 8 & 0xFF) + 0.114 * (argb & 0xFF));
    }
}
