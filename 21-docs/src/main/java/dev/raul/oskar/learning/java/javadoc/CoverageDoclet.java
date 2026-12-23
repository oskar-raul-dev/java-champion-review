package dev.raul.oskar.learning.java.javadoc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.ElementFilter;
import jdk.javadoc.doclet.Doclet;
import jdk.javadoc.doclet.DocletEnvironment;
import jdk.javadoc.doclet.Reporter;

/**
 * Un doclet propio: en lugar de HTML, escribe un reporte de <em>cobertura de documentación</em> con los tipos y
 * miembros públicos que no tienen comentario. Recorre el modelo de {@code javax.lang.model} que le da javadoc y lee
 * los comentarios con {@code DocTrees}.
 */
public final class CoverageDoclet implements Doclet {

    private Path output = Path.of("cobertura-doc.txt");

    /** javadoc crea el doclet por reflexión: necesita un constructor público sin argumentos. */
    public CoverageDoclet() {
    }

    @Override
    public void init(Locale locale, Reporter reporter) {
    }

    @Override
    public String getName() {
        return "cobertura";
    }

    @Override
    public Set<? extends Option> getSupportedOptions() {
        return Set.of(new Option() {
            @Override
            public int getArgumentCount() {
                return 1;
            }

            @Override
            public String getDescription() {
                return "archivo del reporte";
            }

            @Override
            public Kind getKind() {
                return Kind.STANDARD;
            }

            @Override
            public List<String> getNames() {
                return List.of("-out");
            }

            @Override
            public String getParameters() {
                return "<archivo>";
            }

            @Override
            public boolean process(String option, List<String> arguments) {
                output = Path.of(arguments.getFirst());
                return true;
            }
        });
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latest();
    }

    @Override
    public boolean run(DocletEnvironment env) {
        List<String> missing = new ArrayList<>();
        int total = 0;
        for (TypeElement type : ElementFilter.typesIn(env.getIncludedElements())) {
            List<Element> elements = new ArrayList<>(List.of(type));
            type.getEnclosedElements().stream()
                    .filter(e -> e.getModifiers().contains(Modifier.PUBLIC))
                    .filter(e -> e.getKind() == ElementKind.METHOD || e.getKind() == ElementKind.CONSTRUCTOR
                            || e.getKind() == ElementKind.FIELD)
                    .filter(e -> !env.getElementUtils().getOrigin(e).equals(javax.lang.model.util.Elements.Origin.MANDATED))
                    .forEach(elements::add);
            for (Element e : elements) {
                total++;
                if (env.getDocTrees().getDocCommentTree(e) == null) {
                    missing.add(type.getSimpleName() + (e == type ? "" : "#" + e));
                }
            }
        }
        String report = "documentados: " + (total - missing.size()) + " de " + total + "\n"
                + missing.stream().map(m -> "sin comentario: " + m + "\n").reduce("", String::concat);
        try {
            Files.writeString(output, report);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return true;
    }
}
