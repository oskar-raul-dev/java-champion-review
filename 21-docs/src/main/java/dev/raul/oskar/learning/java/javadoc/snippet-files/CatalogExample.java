import dev.raul.oskar.learning.java.javadoc.Catalog;
import dev.raul.oskar.learning.java.javadoc.Price;
import java.util.Map;

/** El fragmento externo del Javadoc de Catalog: si la API cambia, este archivo deja de compilar en JavadocTest. */
class CatalogExample {
    long example() {
        // @start region="uso"
        Catalog catalog = new Catalog(Map.of("TAZ-0001", new Price(8_500, "MXN")));
        return catalog.withVat("TAZ-0001"); // @link substring="withVat" target="Catalog#withVat(String)"
        // @end
    }
}
