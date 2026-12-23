package smelly;

// Dos clases con el mismo bloque copiado y pegado: CPD las encuentra.
public class DuplicateB {

    public long shippingB(long subtotalCents, int weightGrams, boolean express) {
        long cost;
        if (subtotalCents >= 50_000) {
            cost = 0;
        } else if (weightGrams <= 1_000) {
            cost = 9_900;
        } else {
            int extraKg = (weightGrams - 1_000 + 999) / 1_000;
            cost = 9_900 + extraKg * 2_500;
        }
        if (express) {
            cost += 15_000;
        }
        return cost;
    }
}
