// Programa de varios archivos con el source launcher [22] (JEP 458): java Shop.java encuentra Prices.java solo.
public class Shop {
    public static void main(String[] args) {
        System.out.println("Precio de CAF-0001: " + Prices.of("CAF-0001"));
    }
}
