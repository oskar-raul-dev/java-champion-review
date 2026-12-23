package dev.raul.oskar.learning.java.mavenadvanced;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Arma el proyecto consumidor de la lección: usa {@code stamp-maven-plugin} en su build y declara
 * {@code guard-extension} en {@code .mvn/extensions.xml}. Es lo que un equipo haría para adoptar un plugin y una
 * extensión propios.
 */
public final class Consumer {

    public static final String GROUP = "dev.raul.oskar.learning.java";
    public static final String VERSION = "0.1.0-SNAPSHOT";

    private Consumer() {
    }

    /** Escribe el consumidor en {@code dir}; {@code extraDependency} (puede ser vacío) se agrega a sus dependencias. */
    public static Path write(Path dir, String stampPackage, String extraDependency) throws IOException {
        Files.createDirectories(dir.resolve(".mvn"));
        Files.writeString(dir.resolve(".mvn/extensions.xml"), """
                <extensions>
                  <extension>
                    <groupId>%s</groupId><artifactId>guard-extension</artifactId><version>%s</version>
                  </extension>
                </extensions>
                """.formatted(GROUP, VERSION));
        Files.writeString(dir.resolve("pom.xml"), """
                <project xmlns="http://maven.apache.org/POM/4.0.0">
                  <modelVersion>4.0.0</modelVersion>
                  <groupId>demo</groupId><artifactId>tienda-app</artifactId><version>2.5.0</version>
                  <properties><maven.compiler.release>21</maven.compiler.release></properties>
                  <dependencies>%s</dependencies>
                  <build><plugins><plugin>
                    <groupId>%s</groupId><artifactId>stamp-maven-plugin</artifactId><version>%s</version>
                    <executions><execution><goals><goal>stamp</goal></goals></execution></executions>
                    <configuration><packageName>%s</packageName></configuration>
                  </plugin></plugins></build>
                </project>
                """.formatted(extraDependency, GROUP, VERSION, stampPackage));
        Path app = Files.createDirectories(dir.resolve("src/main/java/demo")).resolve("App.java");
        Files.writeString(app, """
                package demo;

                public class App {
                    public static void main(String[] args) {
                        // BuildInfo no existe en src/: la genera el plugin antes de compilar
                        System.out.println(tienda.info.BuildInfo.NAME + " " + tienda.info.BuildInfo.VERSION);
                    }
                }
                """);
        return dir;
    }
}
