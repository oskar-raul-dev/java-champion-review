import java.lang.reflect.Method;
import java.util.Arrays;

/** Los nombres de los parámetros solo llegan al .class con javac -parameters (los usan Spring, Jackson, JUnit). */
public class Params {
    public static long total(long unitCents, int quantity) {
        return unitCents * quantity;
    }

    public static void main(String[] args) throws Exception {
        Method m = Params.class.getMethod("total", long.class, int.class);
        System.out.println(Arrays.toString(Arrays.stream(m.getParameters()).map(p -> p.getName()).toArray()));
    }
}
