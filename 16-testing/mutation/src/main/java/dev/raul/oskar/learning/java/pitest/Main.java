package dev.raul.oskar.learning.java.pitest;

/** Recorrido de la lección {@code pitest}: las reglas de envío. PIT se corre desde Maven o desde {@code PitestTest}. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ShippingRules rules = new ShippingRules(System.out::println);
        System.out.println("Subtotal 499.99, 2.5 kg: " + rules.costCents(49_999, 2_500, false));
        System.out.println("Subtotal 500.00, exprés: " + rules.costCents(50_000, 2_500, true));
        System.out.println("Corre PIT: ./mvnw -f 16-testing/pom.xml -pl mutation test-compile org.pitest:pitest-maven:mutationCoverage");
    }
}
