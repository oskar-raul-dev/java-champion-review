package dev.raul.oskar.learning.java.strings;

import java.util.List;

/**
 * Recorrido corto de la lección {@code strings}: imprime cada trampa con su resultado. Los casos completos están en
 * {@code StringsTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== Pool e identidad ==");
        System.out.println("literales comparten instancia: " + StringPool.literalsShareInstance());
        System.out.println("constantes plegadas al compilar: " + StringPool.constantConcatenationIsFolded());
        System.out.println("concatenación en runtime fuera del pool: " + StringPool.runtimeConcatenationIsNotPooled("ja"));
        System.out.println("intern() da la canónica: " + StringPool.internReturnsCanonical("ja"));

        System.out.println("== Concatenación ==");
        System.out.println(Concatenation.joinWithJoiner(List.of("MXN", "USD", "EUR"), ", "));

        System.out.println("== API moderna ==");
        System.out.println("trim/strip con EM SPACE: " + ModernStringApi.trimVersusStrip("\u2003x\u2003"));
        System.out.print(ModernStringApi.receipt("ORD-00000042", "Ana", "1250.00"));
        System.out.println(ModernStringApi.rule("-", 10));

        System.out.println("== Regex ==");
        System.out.println("SKU válido: " + Regexes.isSku("ELE-0042") + ", inválido: " + Regexes.isSku("ele-42"));
        System.out.println("split: " + Regexes.splitTraps());

        System.out.println("== Unicode ==");
        System.out.println("sin tildes: " + UnicodeText.stripAccents("Canción de José"));
        System.out.println("NBSP con \\s y (?U)\\s: " + UnicodeText.nbspMatchesSpace());
        System.out.println("ROOT y turco: " + UnicodeText.lowerCaseByLocale("TITLE"));
        System.out.println("length y code points de 👍: " + UnicodeText.lengthVersusCodePoints("👍"));
    }
}
