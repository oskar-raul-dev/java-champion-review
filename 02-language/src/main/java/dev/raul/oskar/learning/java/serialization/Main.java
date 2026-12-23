package dev.raul.oskar.learning.java.serialization;

/** Recorrido de la lección {@code serialization}: transient, un flujo forjado y un filtro. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Order copy = (Order) Streams.deserialize(Streams.serialize(new Order("ORD-1", 12_000)));
        System.out.println("Pedido leído: " + copy.id() + ", " + copy.totalCents() + "; campo transient: " + copy.displayCache());
        byte[] forged = Streams.forgeInt(Streams.serialize(new Ranges.NaiveRange(1, 5)), 1, 9);
        var broken = (Ranges.NaiveRange) Streams.deserialize(forged);
        System.out.println("Rango forjado válido? " + broken.valid() + " (el constructor lo habría rechazado)");
        byte[] attack = Streams.serialize(new DangerousReadObject("rm -rf /"));
        try {
            Object o = Streams.deserialize(attack);
            System.out.println("Se esperaba un Order y llegó " + o.getClass().getSimpleName()
                    + "; readObject ya corrió " + DangerousReadObject.EXECUTIONS.get() + " vez");
        } catch (ClassCastException e) {
            System.out.println("el cast llega tarde");
        }
    }
}
