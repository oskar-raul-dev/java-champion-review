package dev.raul.oskar.learning.java.interpreter.guest;

import java.util.List;
import java.util.function.IntBinaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Hito 8: {@code invokedynamic}, en sus dos usos de todos los días. */
public final class Lambdas {

    /** Una interfaz funcional invitada: aquí no sirve un {@code Proxy} del anfitrión. */
    interface Discount {

        int apply(int price);

        default Discount then(Discount other) {
            return price -> other.apply(apply(price));
        }
    }

    private Lambdas() {
    }

    public static String concat(String name, int age, char mark, boolean active, long points, Object nothing) {
        return name + " tiene " + age + mark + active + '\t' + points + 1.5 + nothing;
    }

    public static int capturing(int a, int b) {
        int base = a * 10;
        IntBinaryOperator sum = (x, y) -> base + x + y;
        return sum.applyAsInt(a, b);
    }

    public static int discounts(int price) {
        Discount half = p -> p / 2;
        Discount five = Lambdas::minusFive;
        return half.then(five).apply(price) * 1_000 + five.then(half).apply(price);
    }

    private static int minusFive(int price) {
        return price - 5;
    }

    /** El anfitrión llama a tu intérprete: el {@code stream} es del JDK y las lambdas, no. */
    public static String stream(List<String> words, int length) {
        Predicate<String> isLong = word -> word.length() > length;
        return words.stream().filter(isLong.negate()).map(String::toUpperCase).sorted()
                .collect(Collectors.joining(","));
    }

    public static String references(String text) {
        Supplier<StringBuilder> maker = StringBuilder::new; // constructor
        Supplier<Integer> size = text::length; // método de un objeto ya capturado
        return maker.get().append(text).append(size.get()).toString();
    }

    public static String failing(List<Integer> numbers) {
        try {
            return numbers.stream().map(n -> 10 / n).toList().toString();
        } catch (ArithmeticException e) {
            return "cruzó dos veces la frontera";
        }
    }
}
