package dev.raul.oskar.learning.java.interpreter.guest;

/** Hito 5: objetos, herencia, interfaces y {@code super}. */
public final class Shapes {

    interface Shape {

        int area();

        default int doubled() {
            return area() * 2;
        }
    }

    static class Rectangle implements Shape {

        protected final int width;
        private final int height;

        Rectangle(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        public int area() {
            return width * height;
        }

        int sides() {
            return 4;
        }
    }

    static final class Square extends Rectangle {

        static int created;

        Square(int side) {
            super(side, side);
            created++;
        }

        @Override
        public int area() {
            return super.area() + 1; // para notar quién contesta
        }
    }

    private static final class Node {

        private final int value;
        private Node next;

        private Node(int value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    private Shapes() {
    }

    public static int polymorphic(int size) {
        Shape rectangle = new Rectangle(size, 2);
        Shape square = new Square(size);
        return rectangle.area() * 1_000_000 + square.area() * 1_000 + rectangle.doubled() + ((Rectangle) square).sides();
    }

    public static int reversed(int length) {
        Node list = null;
        for (int i = 1; i <= length; i++) {
            list = new Node(i, list);
        }
        Node previous = null;
        while (list != null) {
            Node next = list.next;
            list.next = previous;
            previous = list;
            list = next;
        }
        int digits = 0;
        for (Node node = previous; node != null; node = node.next) {
            digits = digits * 10 + node.value;
        }
        return digits;
    }

    public static boolean types() {
        Object square = new Square(2);
        Object plain = new Rectangle(1, 1);
        return square instanceof Rectangle && square instanceof Shape && !(plain instanceof Square)
                && !(nothing() instanceof Shape);
    }

    private static Object nothing() {
        return null;
    }

    public static int created() {
        int before = Square.created;
        new Square(1);
        new Square(2);
        return Square.created - before;
    }
}
