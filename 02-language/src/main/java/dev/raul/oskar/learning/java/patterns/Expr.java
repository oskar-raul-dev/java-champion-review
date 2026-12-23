package dev.raul.oskar.learning.java.patterns;

/**
 * Programación orientada a datos: los datos son records sellados y las operaciones son funciones con un
 * {@code switch} exhaustivo. Una operación nueva (simplificar, imprimir) es una función más, sin tocar los records ni
 * escribir un Visitor. El precio: un tipo nuevo obliga a actualizar cada {@code switch} (y el compilador los señala).
 */
public sealed interface Expr permits Expr.Num, Expr.Add, Expr.Mul, Expr.Neg {

    record Num(long value) implements Expr {
    }

    record Add(Expr left, Expr right) implements Expr {
    }

    record Mul(Expr left, Expr right) implements Expr {
    }

    record Neg(Expr operand) implements Expr {
    }

    static long eval(Expr e) {
        return switch (e) {
            case Num(var v) -> v;
            case Add(var l, var r) -> Math.addExact(eval(l), eval(r));
            case Mul(var l, var r) -> Math.multiplyExact(eval(l), eval(r));
            case Neg(var x) -> Math.negateExact(eval(x));
        };
    }

    /** Reglas de simplificación como patrones anidados: x + 0, x · 1, x · 0, −(−x). */
    static Expr simplify(Expr e) {
        return switch (e) {
            case Add(var l, Num(var zero)) when zero == 0 -> simplify(l);
            case Add(Num(var zero), var r) when zero == 0 -> simplify(r);
            case Mul(var l, Num(var one)) when one == 1 -> simplify(l);
            case Mul(var l, Num(var zero)) when zero == 0 -> new Num(0);
            case Neg(Neg(var x)) -> simplify(x);
            case Add(var l, var r) -> new Add(simplify(l), simplify(r));
            case Mul(var l, var r) -> new Mul(simplify(l), simplify(r));
            case Neg(var x) -> new Neg(simplify(x));
            case Num n -> n;
        };
    }

    static String show(Expr e) {
        return switch (e) {
            case Num(var v) -> Long.toString(v);
            case Add(var l, var r) -> "(" + show(l) + " + " + show(r) + ")";
            case Mul(var l, var r) -> show(l) + " × " + show(r);
            case Neg(var x) -> "−" + show(x);
        };
    }
}
