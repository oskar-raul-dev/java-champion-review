package dev.raul.oskar.learning.java.imaging;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.awt.image.LookupOp;
import java.awt.image.RescaleOp;
import java.awt.image.ShortLookupTable;
import java.util.Arrays;

/** Filtros con las operaciones de {@code java.awt.image}. Ninguno cambia la imagen que recibe. */
public final class Filters {

    private Filters() {
    }

    /** Desenfoque: cada píxel pasa a ser el promedio de sus vecinos. */
    public static BufferedImage blur(BufferedImage source, int size) {
        float[] weights = new float[size * size];
        Arrays.fill(weights, 1f / weights.length); // suman 1: el brillo no cambia
        return convolve(source, new Kernel(size, size, weights));
    }

    public static BufferedImage sharpen(BufferedImage source) {
        return convolve(source, new Kernel(3, 3, new float[] {0, -1, 0, -1, 5, -1, 0, -1, 0}));
    }

    /** Bordes: los pesos suman 0, así que una zona lisa queda negra. */
    public static BufferedImage edges(BufferedImage source) {
        return convolve(source, new Kernel(3, 3, new float[] {-1, -1, -1, -1, 8, -1, -1, -1, -1}));
    }

    private static BufferedImage convolve(BufferedImage source, Kernel kernel) {
        // EDGE_NO_OP copia el borde tal cual; el valor por defecto, EDGE_ZERO_FILL, deja un marco negro
        return new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null).filter(source, null);
    }

    /** Multiplica cada canal; lo que pasa de 255 se queda en 255 y ese detalle ya no vuelve. */
    public static BufferedImage brighten(BufferedImage source, float factor) {
        return new RescaleOp(factor, 0, null).filter(source, null);
    }

    /** Negativo, con una tabla: 256 respuestas calculadas una sola vez. */
    public static BufferedImage invert(BufferedImage source) {
        short[] table = new short[256];
        for (int i = 0; i < table.length; i++) {
            table[i] = (short) (255 - i);
        }
        return new LookupOp(new ShortLookupTable(0, table), null).filter(source, null);
    }

    /** Sepia, píxel a píxel: cada canal nuevo depende de los tres, y eso no lo hacen las operaciones de arriba. */
    public static BufferedImage sepia(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int[] pixels = source.getRGB(0, 0, width, height, null, 0, width); // de una vez: uno por uno es mucho más lento
        for (int i = 0; i < pixels.length; i++) {
            int r = pixels[i] >> 16 & 0xFF;
            int g = pixels[i] >> 8 & 0xFF;
            int b = pixels[i] & 0xFF;
            pixels[i] = pixels[i] & 0xFF000000
                    | clamp(0.393 * r + 0.769 * g + 0.189 * b) << 16
                    | clamp(0.349 * r + 0.686 * g + 0.168 * b) << 8
                    | clamp(0.272 * r + 0.534 * g + 0.131 * b);
        }
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        result.setRGB(0, 0, width, height, pixels, 0, width);
        return result;
    }

    /** Sin el límite, 300 se guardaría como 44 y las zonas claras saldrían oscuras. */
    private static int clamp(double value) {
        return (int) Math.min(255, Math.round(value));
    }

    public static BufferedImage scale(BufferedImage source, double factor) {
        AffineTransform transform = AffineTransform.getScaleInstance(factor, factor);
        return new AffineTransformOp(transform, AffineTransformOp.TYPE_BILINEAR).filter(source, null);
    }
}
