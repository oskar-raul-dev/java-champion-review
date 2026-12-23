package dev.raul.oskar.learning.java.maven;

import java.util.Arrays;
import java.util.stream.Collectors;

/** POMs de prueba armados como texto: lo mínimo que Maven necesita para resolver un grafo. */
public final class Poms {

    private Poms() {
    }

    /** {@code "c:2.0"}, {@code "c:2.0:test"} o {@code "c:2.0:compile:excluye-x"} → un {@code <dependency>}. */
    public static String dependency(String spec) {
        String[] p = spec.split(":");
        StringBuilder xml = new StringBuilder("    <dependency><groupId>" + FakeRepo.GROUP + "</groupId><artifactId>" + p[0]
                + "</artifactId>");
        if (p.length > 1 && !p[1].isEmpty()) {
            xml.append("<version>").append(p[1]).append("</version>");
        }
        if (p.length > 2 && !p[2].isEmpty()) {
            xml.append("<scope>").append(p[2]).append("</scope>");
        }
        if (p.length > 3) {
            xml.append("<exclusions><exclusion><groupId>").append(FakeRepo.GROUP).append("</groupId><artifactId>")
                    .append(p[3]).append("</artifactId></exclusion></exclusions>");
        }
        return xml.append("</dependency>\n").toString();
    }

    public static String dependencyManagement(String... specs) {
        return "  <dependencyManagement><dependencies>\n" + Arrays.stream(specs).map(Poms::dependency).collect(Collectors.joining())
                + "  </dependencies></dependencyManagement>\n";
    }

    public static String pom(String group, String artifact, String version, String packaging, String extra, String... deps) {
        return """
                <project xmlns="http://maven.apache.org/POM/4.0.0">
                  <modelVersion>4.0.0</modelVersion>
                  <groupId>%s</groupId><artifactId>%s</artifactId><version>%s</version><packaging>%s</packaging>
                %s  <dependencies>
                %s  </dependencies>
                </project>
                """.formatted(group, artifact, version, packaging, extra,
                Arrays.stream(deps).map(Poms::dependency).collect(Collectors.joining()));
    }

    /** El bloque {@code <repositories>} que apunta al repositorio falso. */
    public static String repository(FakeRepo repo) {
        return "  <repositories><repository><id>falso</id><url>" + repo.root().toUri() + "</url></repository></repositories>\n";
    }
}
