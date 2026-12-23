import java.io.StringReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;

/**
 * Construcciones del lenguaje para ver qué genera javac: cada método es una construcción. Se compila con
 * {@code javac -g -d out Constructs.java} y se mira con {@code javap -c -p} y con los decompiladores.
 */
public class Constructs {

    record Price(String sku, long cents) { }

    /** Autoboxing: valueOf al envolver, intValue al desenvolver. */
    static int boxing(List<Integer> list) {
        Integer boxed = 42;
        list.add(boxed);
        return list.get(0) + 1;
    }

    /** Concatenación: desde 9, un invokedynamic a StringConcatFactory (JEP 280), no StringBuilder. */
    static String concat(String sku, int qty) {
        return sku + " x" + qty;
    }

    /** Lambda y referencia a método: invokedynamic + LambdaMetafactory; el cuerpo, en un método privado sintético. */
    static Function<String, Integer> lambdas(int bonus) {
        Function<String, Integer> length = String::length;
        return s -> length.apply(s) + bonus;
    }

    /** switch sobre String: un lookupswitch sobre hashCode, y equals para confirmar. */
    static int switchOnString(String country) {
        switch (country) {
            case "MX": return 1;
            case "US": return 2;
            default: return 0;
        }
    }

    /** switch sobre un enum de otro archivo: ordinal() traducido por un arreglo $SwitchMap$ en la clase sintética Constructs$1. */
    static String switchOnEnum(Size size) {
        switch (size) {
            case S: return "chica";
            case L: return "grande";
            default: return "mediana";
        }
    }

    /** try-with-resources: close() en todos los caminos y addSuppressed para la excepción del close. */
    static String tryWithResources(String text) throws IOException {
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            return reader.readLine();
        }
    }

    /** Pattern matching en switch [21]: invokedynamic a SwitchBootstraps.typeSwitch. */
    static String patterns(Object o) {
        return switch (o) {
            case Integer i when i > 0 -> "positivo";
            case Integer i -> "entero";
            case String s -> "texto " + s.length();
            default -> "otro";
        };
    }

    /** Clase interna: con nestmates [11] accede a lo privado de la externa sin métodos access$. */
    private int secret = 7;

    class Inner {
        int peek() {
            return secret;
        }
    }
}
