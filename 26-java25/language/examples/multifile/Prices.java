// Compilado por el launcher la primera vez que Shop lo usa.
class Prices {
    static long of(String sku) {
        return sku.startsWith("CAF") ? 12_000 : 0;
    }
}
