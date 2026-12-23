package dev.raul.oskar.learning.java.generics;

import java.util.ArrayList;
import java.util.List;

/** Recorrido de la lección {@code generics}: lo que borra el erasure y lo que sobrevive. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("List<String> y List<Integer> son la misma clase: "
                + Erasure.sameRuntimeClass(new ArrayList<>(), new ArrayList<>()));
        System.out.println("Pero la firma del campo sobrevive: " + Erasure.genericTypeOfField());
        System.out.println("Métodos compare de SkuComparator: " + Erasure.compareMethods());
        var token = new TypeTokens.TypeRef<List<String>>() { };
        System.out.println("Super type token: " + token.type().getTypeName());
        System.out.println(new Bounds.EmailBuilder().to("ana@example.com").subject("Tu pedido").text("Va en camino").build());
    }
}
