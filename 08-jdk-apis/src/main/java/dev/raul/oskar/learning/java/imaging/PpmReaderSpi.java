package dev.raul.oskar.learning.java.imaging;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.imageio.IIOException;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.spi.ImageReaderSpi;
import javax.imageio.stream.ImageInputStream;

/**
 * Un plugin que enseña a {@code ImageIO} a leer PPM binario (P6), el formato más simple que hay. Se anuncia en
 * {@code META-INF/services}: con solo estar en el classpath, {@code ImageIO.read} lo usa.
 */
public final class PpmReaderSpi extends ImageReaderSpi {

    public PpmReaderSpi() {
        super("java-champion-review", "1.0", new String[] {"ppm", "PPM"}, new String[] {"ppm"},
                new String[] {"image/x-portable-pixmap"}, PpmReader.class.getName(),
                new Class<?>[] {ImageInputStream.class}, null, false, null, null, null, null,
                false, null, null, null, null);
    }

    /** ¿Es mío? Se pregunta a todos los plugins, así que hay que dejar el stream donde estaba. */
    @Override
    public boolean canDecodeInput(Object source) throws IOException {
        if (!(source instanceof ImageInputStream input)) {
            return false;
        }
        input.mark();
        try {
            return input.read() == 'P' && input.read() == '6';
        } finally {
            input.reset();
        }
    }

    @Override
    public ImageReader createReaderInstance(Object extension) {
        return new PpmReader(this);
    }

    @Override
    public String getDescription(Locale locale) {
        return "PPM binario (P6)";
    }

    private static final class PpmReader extends ImageReader {

        private int width;
        private int height;
        private boolean headerRead;

        PpmReader(ImageReaderSpi spi) {
            super(spi);
        }

        private ImageInputStream stream() {
            return (ImageInputStream) getInput();
        }

        private void readHeader() throws IOException {
            if (!headerRead) {
                stream().skipBytes(2); // "P6"
                width = nextNumber();
                height = nextNumber();
                if (nextNumber() != 255) {
                    throw new IIOException("Solo se admiten 8 bits por canal");
                }
                headerRead = true;
            }
        }

        private int nextNumber() throws IOException {
            int c = stream().read();
            while (Character.isWhitespace(c) || c == '#') {
                if (c == '#') { // comentario hasta el fin de línea
                    stream().readLine();
                }
                c = stream().read();
            }
            int value = 0;
            for (; c >= '0' && c <= '9'; c = stream().read()) {
                value = Math.addExact(Math.multiplyExact(value, 10), c - '0');
            }
            return value; // ya consumió el espacio que lo separa de lo que sigue
        }

        @Override
        public int getNumImages(boolean allowSearch) {
            return 1;
        }

        @Override
        public int getWidth(int index) throws IOException {
            readHeader();
            return width;
        }

        @Override
        public int getHeight(int index) throws IOException {
            readHeader();
            return height;
        }

        @Override
        public Iterator<ImageTypeSpecifier> getImageTypes(int index) {
            return List.of(ImageTypeSpecifier.createFromBufferedImageType(BufferedImage.TYPE_INT_RGB)).iterator();
        }

        @Override
        public BufferedImage read(int index, ImageReadParam param) throws IOException {
            readHeader();
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            byte[] row = new byte[width * 3];
            for (int y = 0; y < height; y++) {
                stream().readFully(row);
                for (int x = 0; x < width; x++) {
                    image.setRGB(x, y, (row[x * 3] & 0xFF) << 16 | (row[x * 3 + 1] & 0xFF) << 8 | row[x * 3 + 2] & 0xFF);
                }
            }
            return image;
        }

        @Override
        public IIOMetadata getStreamMetadata() {
            return null;
        }

        @Override
        public IIOMetadata getImageMetadata(int index) {
            return null;
        }

        @Override
        public void reset() {
            super.reset();
            headerRead = false;
        }
    }

    /** Los formatos que esta JVM sabe leer, con los nuestros incluidos. */
    public static List<String> readableFormats() {
        List<String> names = new java.util.ArrayList<>(
                java.util.Arrays.stream(javax.imageio.ImageIO.getReaderFormatNames()).map(String::toLowerCase).distinct().toList());
        Collections.sort(names);
        return names;
    }
}
