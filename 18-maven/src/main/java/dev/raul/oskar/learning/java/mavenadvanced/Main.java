package dev.raul.oskar.learning.java.mavenadvanced;

/**
 * Recorrido de la lección {@code mavenadvanced}. El plugin y la extensión viven en {@code 18-maven/extensions};
 * {@code MavenadvancedTest} los instala en un repositorio temporal y los usa desde el consumidor de {@link Consumer}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("Plugin:    18-maven/extensions/stamp-maven-plugin (goal stamp:stamp)");
        System.out.println("Extensión: 18-maven/extensions/guard-extension (.mvn/extensions.xml)");
        System.out.println("Pruébalos: ./mvnw -f 18-maven/pom.xml test -Dtest='MavenadvancedTest'");
    }
}
