import java.lang.reflect.Field;

/** Saluda con la clase que le toque y abre un campo privado del JDK, como hacen las librerías viejas. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        System.out.println(Greeter.greet());
        try {
            Field value = String.class.getDeclaredField("value");
            value.setAccessible(true);
            System.out.println("abierto");
        } catch (Exception e) {
            System.out.println(e.getClass().getSimpleName());
        }
    }
}
