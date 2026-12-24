package dev.raul.oskar.learning.java.imaging;

import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Recorrido de la lección {@code imaging}: una tarjeta de producto dibujada, filtrada, guardada y pasada a texto. */
public final class Main {

    private Main() {
    }

    /** Con un argumento, guarda ahí las imágenes para verlas; sin él, usa un directorio temporal y lo borra. */
    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true"); // antes de tocar AWT: después ya no tiene efecto
        System.out.println("Sin pantalla: " + GraphicsEnvironment.isHeadless());
        System.out.println("Formatos que se leen: " + PpmReaderSpi.readableFormats());

        BufferedImage card = ProductCard.draw("Café de Chiapas", "$120.00");
        Path directory = args.length > 0 ? Files.createDirectories(Path.of(args[0])) : Files.createTempDirectory("imaging");
        Path png = directory.resolve("tarjeta.png");
        Path jpeg = directory.resolve("tarjeta.jpg");
        Path edges = directory.resolve("bordes.png");
        ImageIO.write(card, "png", png.toFile());
        ImageFiles.writeJpeg(card, jpeg, 0.8f);
        ImageIO.write(Filters.edges(card), "png", edges.toFile());
        System.out.println("PNG: " + Files.size(png) + " bytes, JPEG: " + Files.size(jpeg) + " bytes");
        System.out.println(AsciiArt.render(ImageFiles.read(png, 1_000_000), 72));
        if (args.length == 0) {
            for (Path file : new Path[] {png, jpeg, edges, directory}) {
                Files.delete(file);
            }
        }
    }
}
