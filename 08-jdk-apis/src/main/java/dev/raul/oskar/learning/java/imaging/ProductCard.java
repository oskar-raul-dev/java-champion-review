package dev.raul.oskar.learning.java.imaging;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** La tarjeta de un producto dibujada con Java2D, sin pantalla. */
public final class ProductCard {

    public static final int WIDTH = 320;
    public static final int HEIGHT = 160;

    private ProductCard() {
    }

    public static BufferedImage draw(String name, String price) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB); // nace transparente
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(0x6F4E37), WIDTH, HEIGHT, new Color(0xC8A27A)));
            g.fill(new RoundRectangle2D.Double(0, 0, WIDTH, HEIGHT, 40, 40));

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f)); // blanco al 25 %
            g.setColor(Color.WHITE);
            g.fillOval(WIDTH - 90, -40, 140, 140);
            g.setComposite(AlphaComposite.SrcOver);

            centered(g, name, new Font(Font.SANS_SERIF, Font.BOLD, 24), 75);
            centered(g, price, new Font(Font.SANS_SERIF, Font.PLAIN, 20), 115);
        } finally {
            g.dispose(); // recursos nativos: no se espera al GC
        }
        return image;
    }

    /** El ancho del texto depende de la fuente instalada: se mide, no se supone. */
    private static void centered(Graphics2D g, String text, Font font, int baseline) {
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, (WIDTH - metrics.stringWidth(text)) / 2, baseline); // y es la línea base, no la esquina
    }
}
