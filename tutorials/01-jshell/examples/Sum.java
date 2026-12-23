import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;

/** Suma los montos que llegan por la entrada estándar, uno por línea. Source launcher: {@code java Sum.java < montos.txt}. */
public class Sum {

    public static void main(String[] args) throws IOException {
        var in = new BufferedReader(new InputStreamReader(System.in));
        BigDecimal total = in.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("total = " + total);
    }
}
