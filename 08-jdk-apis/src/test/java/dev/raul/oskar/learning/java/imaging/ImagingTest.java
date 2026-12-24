package dev.raul.oskar.learning.java.imaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.Color;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.ImagingOpException;
import java.awt.image.IndexColorModel;
import java.awt.image.Kernel;
import java.awt.image.WritableRaster;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadataFormatImpl;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImagingTest {

    /** Mitad izquierda negra y mitad derecha blanca. */
    private static BufferedImage halves(int type) {
        BufferedImage image = new BufferedImage(20, 10, type);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 10, 10);
        g.setColor(Color.WHITE);
        g.fillRect(10, 0, 10, 10);
        g.dispose();
        return image;
    }

    private static BufferedImage solid(int rgb) {
        BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }

    private static int red(BufferedImage image, int x, int y) {
        return image.getRGB(x, y) >> 16 & 0xFF;
    }

    @Nested
    class Pixels {

        @Test
        void anImageIsNumbersPlusTheirMeaning() {
            BufferedImage image = new BufferedImage(2, 1, BufferedImage.TYPE_3BYTE_BGR);
            image.setRGB(0, 0, 0xFF8040);
            WritableRaster raster = image.getRaster();
            assertThat(raster.getPixel(0, 0, (int[]) null)).containsExactly(0xFF, 0x80, 0x40);
            byte[] stored = (byte[]) raster.getDataElements(0, 0, 2, 1, null);
            assertThat(stored).hasSize(6); // tres bytes por píxel; un INT_RGB gasta cuatro
            raster.setSample(1, 0, 2, 200); // banda 2: azul. El Raster no sabe de colores, el ColorModel sí
            assertThat(new Color(image.getRGB(1, 0))).isEqualTo(new Color(0, 0, 200));
        }

        @Test
        void theTypeDecidesWhichColorsFit() {
            BufferedImage gray = new BufferedImage(1, 1, BufferedImage.TYPE_BYTE_GRAY);
            gray.setRGB(0, 0, 0xFF0000);
            Color stored = new Color(gray.getRGB(0, 0));
            assertThat(stored.getRed()).isEqualTo(stored.getGreen()).isEqualTo(stored.getBlue()).isNotEqualTo(255);

            BufferedImage indexed = new BufferedImage(1, 1, BufferedImage.TYPE_BYTE_INDEXED); // paleta de 256, como GIF
            indexed.setRGB(0, 0, 0x123456);
            assertThat(indexed.getColorModel()).isInstanceOf(IndexColorModel.class);
            assertThat(indexed.getRGB(0, 0) & 0xFFFFFF).isNotEqualTo(0x123456); // el más parecido que tenía
        }

        @Test
        void aSubimageSharesThePixels() {
            BufferedImage image = halves(BufferedImage.TYPE_INT_RGB);
            image.getSubimage(0, 0, 5, 5).setRGB(0, 0, 0xFF0000);
            assertThat(image.getRGB(0, 0) & 0xFFFFFF).isEqualTo(0xFF0000); // es una vista, no una copia
        }
    }

    @Nested
    class FilterTests {

        private final BufferedImage image = halves(BufferedImage.TYPE_INT_RGB);

        @Test
        void blurMixesTheBorderAndKeepsTheRest() {
            BufferedImage blurred = Filters.blur(image, 3);
            assertThat(red(blurred, 9, 5)).isBetween(80, 90); // un tercio de sus vecinos es blanco
            assertThat(red(blurred, 3, 5)).isZero();
            assertThat(red(blurred, 16, 5)).isBetween(253, 255);
            assertThat(red(image, 9, 5)).isZero(); // la original sigue igual
        }

        @Test
        void edgesOnlyRemainWhereSomethingChanges() {
            BufferedImage edges = Filters.edges(image);
            assertThat(red(edges, 10, 5)).isEqualTo(255);
            assertThat(red(edges, 3, 5)).isZero();
            assertThat(red(edges, 16, 5)).isZero();
        }

        @Test
        void theDefaultConvolutionPaintsABlackFrame() {
            float[] nothing = {0, 0, 0, 0, 1, 0, 0, 0, 0}; // un filtro que no hace nada
            BufferedImage result = new ConvolveOp(new Kernel(3, 3, nothing)).filter(solid(0xFFFFFF), null);
            assertThat(red(result, 4, 4)).isEqualTo(255);
            assertThat(red(result, 0, 0)).isZero(); // EDGE_ZERO_FILL
            assertThat(red(Filters.blur(solid(0xFFFFFF), 3), 0, 0)).isEqualTo(255); // EDGE_NO_OP
        }

        @Test
        void aFilterCannotWriteOnItsOwnSource() {
            ConvolveOp op = new ConvolveOp(new Kernel(1, 1, new float[] {1}));
            assertThatThrownBy(() -> op.filter(image, image)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void someFormatsAreNotSupportedByEveryOperation() {
            BufferedImage indexed = halves(BufferedImage.TYPE_BYTE_INDEXED);
            assertThatThrownBy(() -> Filters.invert(indexed)) // la paleta no son colores
                    .isInstanceOfAny(IllegalArgumentException.class, ImagingOpException.class);
        }

        @Test
        void brighteningLosesWhatGoesOver() {
            BufferedImage twice = Filters.brighten(solid(0x64C8FF), 2); // 100, 200, 255
            assertThat(new Color(twice.getRGB(0, 0))).isEqualTo(new Color(200, 255, 255));
            assertThat(new Color(Filters.brighten(twice, 0.5f).getRGB(0, 0)).getGreen()).isLessThan(200); // ya no vuelve
        }

        @Test
        void invertTwiceIsTheOriginal() {
            assertThat(Filters.invert(solid(0x102030)).getRGB(0, 0) & 0xFFFFFF).isEqualTo(0xEFDFCF);
            assertThat(Filters.invert(Filters.invert(solid(0x102030))).getRGB(0, 0) & 0xFFFFFF).isEqualTo(0x102030);
        }

        @Test
        void sepiaIsWarmAndClamped() {
            Color white = new Color(Filters.sepia(solid(0xFFFFFF)).getRGB(0, 0));
            assertThat(white).isEqualTo(new Color(255, 255, 239)); // sin el tope, el rojo daría 344
            Color gray = new Color(Filters.sepia(solid(0x646464)).getRGB(0, 0));
            assertThat(gray.getRed()).isGreaterThan(gray.getGreen());
            assertThat(gray.getGreen()).isGreaterThan(gray.getBlue());
        }

        @Test
        void scalingChangesTheSize() {
            BufferedImage half = Filters.scale(image, 0.5);
            assertThat(half.getWidth()).isEqualTo(10);
            assertThat(half.getHeight()).isEqualTo(5);
            assertThat(red(half, 1, 2)).isZero();
            assertThat(red(half, 8, 2)).isEqualTo(255);
        }
    }

    @Nested
    class Drawing {

        @Test
        void drawingNeedsNoScreenButAWindowDoes() {
            assertThat(GraphicsEnvironment.isHeadless()).isTrue();
            BufferedImage card = ProductCard.draw("Café", "$120.00");
            assertThat(card.getRGB(0, 0) >>> 24).isZero(); // la esquina redondeada queda transparente
            assertThat(card.getRGB(ProductCard.WIDTH / 2, 5) >>> 24).isEqualTo(255);
            assertThatThrownBy(() -> new Frame("ventana")).isInstanceOf(HeadlessException.class);
        }

        @Test
        void antialiasingLeavesHalfCoveredPixels() {
            int partial = 0;
            for (int pixel : ProductCard.draw("Café", "$120.00").getRGB(0, 0, 320, 160, null, 0, 320)) {
                int alpha = pixel >>> 24;
                if (alpha > 0 && alpha < 255) {
                    partial++;
                }
            }
            assertThat(partial).isPositive(); // los píxeles que la curva cubre a medias
        }

        @Test
        void asciiArtFollowsTheLight() {
            assertThat(AsciiArt.render(halves(BufferedImage.TYPE_INT_RGB), 4)).isEqualTo("  @@\n");
            assertThat(AsciiArt.luminance(0xFF00FF00)).isGreaterThan(AsciiArt.luminance(0xFF0000FF) * 5);
        }
    }

    @Nested
    class FilesAndFormats {

        @TempDir
        private Path directory;

        @Test
        void pngIsExactAndJpegIsNot() throws Exception {
            BufferedImage image = halves(BufferedImage.TYPE_INT_RGB);
            image.setRGB(3, 3, 0x12AB34);
            Path png = directory.resolve("a.png");
            Path jpeg = directory.resolve("a.jpg");
            ImageIO.write(image, "png", png.toFile());
            ImageFiles.writeJpeg(image, jpeg, 0.5f);
            assertThat(ImageFiles.read(png, 1_000).getRGB(3, 3) & 0xFFFFFF).isEqualTo(0x12AB34);
            assertThat(ImageFiles.read(jpeg, 1_000).getRGB(3, 3) & 0xFFFFFF).isNotEqualTo(0x12AB34);
        }

        @Test
        void aJpegWithTransparencyIsNotWrittenAndNobodyComplains() throws Exception {
            BufferedImage card = ProductCard.draw("Café", "$120.00");
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            assertThat(ImageIO.write(card, "jpg", output)).isFalse(); // solo lo dice el valor de retorno
            assertThat(output.size()).isZero();
            Path file = directory.resolve("tarjeta.jpg");
            ImageFiles.writeJpeg(card, file, 0.9f);
            assertThat(red(ImageFiles.read(file, 1_000_000), 0, 0)).isGreaterThan(250); // la esquina, ya sobre blanco
        }

        @Test
        void qualityTradesSizeForDetail() throws Exception {
            BufferedImage card = ProductCard.draw("Café de Chiapas", "$120.00");
            Path low = directory.resolve("baja.jpg");
            Path high = directory.resolve("alta.jpg");
            ImageFiles.writeJpeg(card, low, 0.1f);
            ImageFiles.writeJpeg(card, high, 1f);
            assertThat(Files.size(low) * 3).isLessThan(Files.size(high));
        }

        @Test
        void anUnknownFileIsNullOrAnError() throws Exception {
            Path text = Files.writeString(directory.resolve("foto.png"), "no soy una imagen");
            assertThat(ImageIO.read(text.toFile())).isNull(); // y el NPE sale lejos de aquí
            assertThatIOException().isThrownBy(() -> ImageFiles.read(text, 1_000)).withMessageContaining("desconocido");
        }

        @Test
        void theSizeIsCheckedBeforeDecoding() throws Exception {
            Path file = directory.resolve("grande.png");
            ImageIO.write(new BufferedImage(5_000, 5_000, BufferedImage.TYPE_BYTE_BINARY), "png", file.toFile());
            assertThat(Files.size(file)).isLessThan(10_000); // 25 millones de píxeles en menos de 10 KB
            assertThatIOException().isThrownBy(() -> ImageFiles.read(file, 1_000_000)).withMessageContaining("25000000");
        }

        @Test
        void tiffIsBuiltInAndMetadataIsATree() throws Exception {
            Path file = directory.resolve("a.tiff");
            assertThat(ImageIO.write(halves(BufferedImage.TYPE_INT_RGB), "tiff", file.toFile())).isTrue(); // desde [9]
            try (var input = ImageIO.createImageInputStream(file.toFile())) {
                ImageReader reader = ImageIO.getImageReaders(input).next();
                reader.setInput(input);
                assertThat(reader.getFormatName()).isEqualTo("tif");
                var tree = reader.getImageMetadata(0).getAsTree(IIOMetadataFormatImpl.standardMetadataFormatName);
                assertThat(tree.getNodeName()).isEqualTo("javax_imageio_1.0");
                assertThat(tree.getChildNodes().getLength()).isPositive();
                reader.dispose();
            }
        }

        @Test
        void aPluginOnTheClasspathTeachesANewFormat() throws Exception {
            ByteArrayOutputStream ppm = new ByteArrayOutputStream();
            ppm.write("P6\n# dos píxeles\n2 1\n255\n".getBytes(StandardCharsets.UTF_8));
            ppm.write(new byte[] {(byte) 255, 0, 0, 0, 0, (byte) 255});
            Path file = Files.write(directory.resolve("a.ppm"), ppm.toByteArray());
            BufferedImage image = ImageIO.read(file.toFile()); // ImageIO de siempre, sin nombrar nuestra clase
            assertThat(image.getRGB(0, 0) & 0xFFFFFF).isEqualTo(0xFF0000);
            assertThat(image.getRGB(1, 0) & 0xFFFFFF).isEqualTo(0x0000FF);
            assertThat(ImageFiles.read(file, 10).getWidth()).isEqualTo(2);
        }
    }
}
