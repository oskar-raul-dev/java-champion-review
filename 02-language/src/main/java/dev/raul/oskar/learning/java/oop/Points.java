package dev.raul.oskar.learning.java.oop;

import java.util.Objects;

/**
 * El contrato de {@code equals} con herencia: agregar un campo en una subclase rompe la simetría (con
 * {@code instanceof}) o la sustitución de Liskov (con {@code getClass}). La salida es la composición, o un
 * {@code record}, que es {@code final} (EJ-10).
 */
public final class Points {

    private Points() {
    }

    /** {@code equals} con {@code instanceof}: acepta subclases. */
    public static class Point {
        final int x;
        final int y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Point p && p.x == x && p.y == y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    /** Agrega un color y redefine {@code equals}: ahora {@code point.equals(colored)} y {@code colored.equals(point)} difieren. */
    public static final class ColorPoint extends Point {
        final String color;

        public ColorPoint(int x, int y, String color) {
            super(x, y);
            this.color = color;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ColorPoint cp && super.equals(cp) && cp.color.equals(color);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), color);
        }
    }

    /** La composición: un punto con color <em>tiene</em> un punto; no pretende ser uno. */
    public record ColoredPoint(PointRecord point, String color) {
    }

    /** Un record: {@code equals}, {@code hashCode} y {@code toString} generados, y {@code final}. */
    public record PointRecord(int x, int y) {
    }

    /** Llave mutable: si cambia después de entrar a un {@code HashSet}, queda en el cubo equivocado. */
    public static final class MutableKey {
        int value;

        public MutableKey(int value) {
            this.value = value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof MutableKey k && k.value == value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    /**
     * Una "entidad" con id generado al persistir y {@code equals} por id: su {@code hashCode} cambia cuando se guarda,
     * igual que una entidad JPA con {@code @GeneratedValue}.
     */
    public static final class CustomerEntity {
        private Long id;
        private final String email;

        public CustomerEntity(String email) {
            this.email = email;
        }

        /** Lo que haría el ORM al hacer {@code persist}. */
        public void assignId(long generated) {
            this.id = generated;
        }

        public String email() {
            return email;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CustomerEntity c && Objects.equals(id, c.id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }
    }
}
