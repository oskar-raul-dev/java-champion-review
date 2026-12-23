package dev.raul.oskar.learning.java.versions;

import java.util.ArrayList;
import java.util.List;

/** Recorrido de la lección {@code versions}: la matriz programa × LTS con las JDK instaladas. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        List<Jdks.Jdk> jdks = new ArrayList<>();
        for (int v : Jdks.LTS) {
            Jdks.find(v).ifPresent(jdks::add);
        }
        System.out.println("JDK instaladas: " + jdks.stream().map(Jdks.Jdk::feature).toList());
        if (args.length > 0 && args[0].equals("--matrix")) {
            Migration.matrix(jdks).forEach((probe, row) -> System.out.printf("%-15s %s%n", probe, row));
        } else {
            System.out.println("Con --matrix corre cada programa en cada JDK (tarda unos segundos)");
        }
        System.out.println("¿Es LTS la 29? " + Releases.isLts(29) + "; ¿la 23? " + Releases.isLts(23));
    }
}
