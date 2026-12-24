import java.util.List;

/** La que ven las JDK 21 en adelante. */
final class Greeter {

    private Greeter() {
    }

    static String greet() {
        return "META-INF/versions/21, con " + List.of("getFirst").getFirst();
    }
}
