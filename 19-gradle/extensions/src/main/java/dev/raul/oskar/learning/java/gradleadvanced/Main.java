package dev.raul.oskar.learning.java.gradleadvanced;

/** Recorrido de la lección {@code gradleadvanced}: el plugin se prueba con TestKit, no con un {@code main}. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Plugin dev.raul.oskar.checksums: " + ChecksumPlugin.class.getName());
        System.out.println("Pruébalo: (cd 19-gradle/extensions && ./gradlew test)");
    }
}
