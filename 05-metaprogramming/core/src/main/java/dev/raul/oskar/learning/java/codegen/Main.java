package dev.raul.oskar.learning.java.codegen;

import java.util.ArrayList;
import java.util.List;

/** Recorrido de la lección {@code codegen}: un record generado como fuente y una regla generada como bytecode. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        RecordSpec spec = new RecordSpec("shop", "Product",
                List.of(new RecordSpec.Field("String", "sku"), new RecordSpec.Field("long", "cents")));
        String source = SourceGenerators.javaPoet(spec);
        System.out.println(source);
        Class<?> product = RuntimeCompiler.compile(spec.qualifiedName(), source);
        System.out.println(product.getConstructor(String.class, long.class).newInstance("CAF-0001", 12_000L));

        PriceRule rule = BytecodeRules.fixed(9_900);
        System.out.println(rule.getClass().getName() + " → " + rule.apply(12_000));
        List<String> calls = new ArrayList<>();
        BytecodeRules.recording(StringBuilderLike.class, calls).append("a").append("b");
        System.out.println("llamadas: " + calls);
    }

    /** Una clase cualquiera, no final, para interceptar. */
    public static class StringBuilderLike {
        public StringBuilderLike append(String text) {
            return this;
        }
    }
}
