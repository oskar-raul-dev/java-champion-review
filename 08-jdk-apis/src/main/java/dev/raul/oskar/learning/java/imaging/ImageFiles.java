package dev.raul.oskar.learning.java.imaging;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

/** Leer y escribir con {@link ImageIO}, sin fiarse del archivo. */
public final class ImageFiles {

    private ImageFiles() {
    }

    /**
     * Lee una imagen solo si no pasa de {@code maxPixels}. Un PNG de pocos KB puede medir 30,000 × 30,000: descomprimido
     * son gigabytes. El tamaño está en el encabezado, así que se mira antes de decodificar.
     */
    public static BufferedImage read(Path file, long maxPixels) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(file.toFile())) {
            if (input == null) {
                throw new IOException("No se puede abrir " + file);
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input); // por contenido, no por extensión
            if (!readers.hasNext()) {
                throw new IOException("Formato de imagen desconocido: " + file.getFileName());
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                if (pixels > maxPixels) {
                    throw new IOException("Imagen demasiado grande: " + pixels + " píxeles");
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        }
    }

    /** JPEG con calidad de 0 a 1. No admite transparencia: primero se pinta sobre un fondo. */
    public static void writeJpeg(BufferedImage image, Path file, float quality) throws IOException {
        Files.deleteIfExists(file); // createImageOutputStream no lo vacía: quedaría la cola de uno más largo
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        try (ImageOutputStream output = ImageIO.createImageOutputStream(file.toFile())) {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(quality);
            writer.setOutput(output);
            writer.write(null, new IIOImage(flatten(image, Color.WHITE), null, null), param);
        } finally {
            writer.dispose();
        }
    }

    public static BufferedImage flatten(BufferedImage image, Color background) {
        BufferedImage opaque = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = opaque.createGraphics();
        g.drawImage(image, 0, 0, background, null);
        g.dispose();
        return opaque;
    }
}
