/** Usa String.isBlank, que llegó en Java 11: compila con -source/-target 8 y explota en una JVM 8; --release 8 lo detecta. */
public class Blank {
    public static void main(String[] args) {
        System.out.println("  ".isBlank());
    }
}
