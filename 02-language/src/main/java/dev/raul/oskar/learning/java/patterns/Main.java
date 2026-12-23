package dev.raul.oskar.learning.java.patterns;

import java.time.DayOfWeek;

/** Recorrido de la lección {@code patterns}: el switch viejo y el nuevo, los pagos y el evaluador. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Sábado, switch viejo: " + Switches.deliveryDaysOld(DayOfWeek.SATURDAY) + " día(s) (debía ser 2)");
        System.out.println("Sábado, switch nuevo: " + Switches.deliveryDays(DayOfWeek.SATURDAY));
        var card = new Payments.Card("VISA", "4242", false);
        System.out.println(Payments.describe(card) + ": comisión " + Payments.feeCents(card, 100_000) + " centavos");
        Expr e = new Expr.Add(new Expr.Mul(new Expr.Num(3), new Expr.Num(1)), new Expr.Neg(new Expr.Neg(new Expr.Num(4))));
        System.out.println(Expr.show(e) + " = " + Expr.eval(e) + "; simplificada: " + Expr.show(Expr.simplify(e)));
    }
}
