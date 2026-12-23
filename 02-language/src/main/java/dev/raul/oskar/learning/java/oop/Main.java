package dev.raul.oskar.learning.java.oop;

import java.util.List;

/**
 * Recorrido corto de la lección {@code oop}. Los casos completos están en {@code OopTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== Orden de inicialización ==");
        InitOrder.reset();
        InitOrder.createChild().forEach(step -> System.out.println("  " + step));

        System.out.println("== Clases anidadas ==");
        System.out.println("UsesOuter: " + Nesting.syntheticFields(Nesting.UsesOuter.class));
        System.out.println("IgnoresOuter: " + Nesting.syntheticFields(Nesting.IgnoresOuter.class));

        System.out.println("== equals con herencia ==");
        var p = new Points.Point(1, 2);
        var cp = new Points.ColorPoint(1, 2, "rojo");
        System.out.println("p.equals(cp) = " + p.equals(cp) + ", cp.equals(p) = " + cp.equals(p));

        System.out.println("== La Tienda ==");
        var order = Shop.Order.place(new Shop.OrderId(42), new Shop.CustomerId(7),
                List.of(new Shop.OrderLine("ELE-0042", 2, 129_900)));
        System.out.println(order.id() + " total " + order.totalCents() + " centavos, " + order.status());
        System.out.println("comisión con tarjeta: " + Shop.feeCents(new Shop.Card("4242"), order.totalCents()));
        System.out.println(new Defaults.SeasonalDiscount().describe());
    }
}
