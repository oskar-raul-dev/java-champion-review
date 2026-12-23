package dev.raul.oskar.learning.java.solid;

/**
 * LSP con el ejemplo clásico: un cuadrado <em>es</em> un rectángulo en geometría, pero no en un programa donde los
 * rectángulos son mutables. Quien recibe un {@link MutableRectangle} espera que cambiar el ancho no cambie el alto.
 */
public final class Shapes {

    private Shapes() {
    }

    public static class MutableRectangle {
        protected int width;
        protected int height;

        public MutableRectangle(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public void setWidth(int width) {
            this.width = width;
        }

        public void setHeight(int height) {
            this.height = height;
        }

        public int area() {
            return width * height;
        }
    }

    /** Viola LSP: para seguir siendo cuadrado, cada setter cambia los dos lados. */
    public static final class MutableSquare extends MutableRectangle {
        public MutableSquare(int side) {
            super(side, side);
        }

        @Override
        public void setWidth(int width) {
            this.width = width;
            this.height = width;
        }

        @Override
        public void setHeight(int height) {
            this.width = height;
            this.height = height;
        }
    }

    /** El código cliente que asume el contrato del rectángulo: ancho y alto son independientes. */
    public static int stretch(MutableRectangle r) {
        r.setWidth(5);
        r.setHeight(4);
        return r.area(); // 20 para un rectángulo; 16 para el "cuadrado"
    }

    /** La solución: inmutables. Sin setters no hay contrato que romper; "cambiar" crea otra figura. */
    public sealed interface Shape permits Rectangle, Square {
        int area();
    }

    public record Rectangle(int width, int height) implements Shape {
        public Rectangle withWidth(int newWidth) {
            return new Rectangle(newWidth, height);
        }

        @Override
        public int area() {
            return width * height;
        }
    }

    public record Square(int side) implements Shape {
        public Rectangle withWidth(int newWidth) {
            return new Rectangle(newWidth, side); // deja de ser cuadrado, y el tipo lo dice
        }

        @Override
        public int area() {
            return side * side;
        }
    }
}
