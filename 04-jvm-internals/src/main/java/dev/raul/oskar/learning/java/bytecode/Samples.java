package dev.raul.oskar.learning.java.bytecode;

import java.util.List;
import java.util.function.Supplier;

/** Código Java cuyo bytecode se mira en {@code BytecodeTest} con javap: cada método enseña una construcción. */
public class Samples {

    private int stock = 5;

    public static int add(int a, int b) {
        return a + b; // iload_0, iload_1, iadd, ireturn: una máquina de pila
    }

    /** Los cuatro invoke "clásicos" en un solo método. */
    public int calls(List<String> skus) {
        int total = add(1, 2);          // invokestatic
        String s = toString();          // invokevirtual
        int n = skus.size();            // invokeinterface
        Object o = new Object();        // new + invokespecial (el constructor)
        return total + s.length() + n + o.hashCode();
    }

    public static String label(String sku, int qty) {
        return sku + " × " + qty;        // invokedynamic makeConcatWithConstants (JEP 280, Java 9)
    }

    public static Supplier<String> lazy(String sku) {
        return () -> sku.toLowerCase(); // invokedynamic con LambdaMetafactory; el cuerpo es un método privado sintético
    }

    public static String kind(int units) {
        if (units > 10) {               // una rama: el método lleva StackMapTable
            return "mayoreo";
        }
        return "menudeo";
    }

    /** Una clase anidada que lee un campo privado de la externa: con nestmates [11], sin métodos access$000. */
    public class Inner {
        public int peek() {
            return stock;
        }
    }
}
