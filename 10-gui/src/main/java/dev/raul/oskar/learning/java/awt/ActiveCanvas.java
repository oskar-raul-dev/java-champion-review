package dev.raul.oskar.learning.java.awt;

import java.awt.Canvas;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.image.BufferStrategy;
import java.util.function.Consumer;

/** Render activo: la app pinta cuando quiere, sin esperar a que el sistema llame a {@code paint}. */
public final class ActiveCanvas {

    private final Canvas canvas = new Canvas();

    public ActiveCanvas(int width, int height) {
        canvas.setSize(width, height);
        canvas.setIgnoreRepaint(true); // que el sistema no pinte encima
    }

    public Canvas component() {
        return canvas;
    }

    /** Pinta un cuadro completo en un buffer oculto y lo muestra de una vez. El canvas ya tiene que estar en pantalla. */
    public void render(Consumer<Graphics2D> scene) {
        if (canvas.getBufferStrategy() == null) {
            canvas.createBufferStrategy(2);
        }
        BufferStrategy strategy = canvas.getBufferStrategy();
        do {
            do { // la memoria de vídeo se puede perder a medio cuadro: entonces se repite
                Graphics2D g = (Graphics2D) strategy.getDrawGraphics();
                try {
                    g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                    scene.accept(g);
                } finally {
                    g.dispose();
                }
            } while (strategy.contentsRestored());
            strategy.show();
        } while (strategy.contentsLost());
        Toolkit.getDefaultToolkit().sync(); // en algunos sistemas, sin esto el cuadro llega tarde
    }
}
