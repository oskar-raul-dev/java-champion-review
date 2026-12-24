package dev.raul.oskar.learning.java.awt;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/** Un layout propio: columnas iguales, tantas como quepan con un ancho mínimo. Al estrechar la ventana, baja de fila. */
public final class ColumnsLayout implements LayoutManager {

    private final int minWidth;
    private final int gap;

    public ColumnsLayout(int minWidth, int gap) {
        this.minWidth = minWidth;
        this.gap = gap;
    }

    int columns(int width) {
        return Math.max(1, (width + gap) / (minWidth + gap));
    }

    /** Lo llama AWT cada vez que el contenedor cambia de tamaño o deja de ser válido. */
    @Override
    public void layoutContainer(Container parent) {
        synchronized (parent.getTreeLock()) { // el candado de AWT para todo el árbol de componentes
            Insets insets = parent.getInsets();
            int width = parent.getWidth() - insets.left - insets.right;
            int columns = columns(width);
            int cellWidth = (width - gap * (columns - 1)) / columns;
            int cellHeight = cellHeight(parent);
            for (int i = 0; i < parent.getComponentCount(); i++) {
                parent.getComponent(i).setBounds(insets.left + i % columns * (cellWidth + gap),
                        insets.top + i / columns * (cellHeight + gap), cellWidth, cellHeight);
            }
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets insets = parent.getInsets();
            int width = parent.getWidth() > 0 ? parent.getWidth() : minWidth * 3 + gap * 2;
            int columns = columns(width - insets.left - insets.right);
            int rows = (parent.getComponentCount() + columns - 1) / columns;
            return new Dimension(width, insets.top + insets.bottom + rows * cellHeight(parent) + Math.max(0, rows - 1) * gap);
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return new Dimension(minWidth, cellHeight(parent));
    }

    private static int cellHeight(Container parent) {
        int height = 0;
        for (Component child : parent.getComponents()) {
            height = Math.max(height, child.getPreferredSize().height);
        }
        return height;
    }

    @Override
    public void addLayoutComponent(String name, Component component) {
        // solo para layouts con nombres de posición, como BorderLayout
    }

    @Override
    public void removeLayoutComponent(Component component) {
        // no se guarda nada por componente
    }
}
