package dev.raul.oskar.learning.java.javadoc;

import com.sun.source.doctree.DocTree;
import com.sun.source.doctree.UnknownBlockTagTree;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.lang.model.element.Element;
import jdk.javadoc.doclet.Taglet;

/**
 * Un taglet para la etiqueta de bloque {@code @java 21}: la pinta como una insignia ("Java 21+"). Se pasa a javadoc
 * con {@code -taglet} y {@code -tagletpath}.
 */
public final class JavaVersionTaglet implements Taglet {

    /** javadoc crea el taglet por reflexión: necesita un constructor público sin argumentos. */
    public JavaVersionTaglet() {
    }

    @Override
    public Set<Location> getAllowedLocations() {
        return EnumSet.of(Location.TYPE, Location.METHOD, Location.CONSTRUCTOR, Location.FIELD);
    }

    @Override
    public boolean isInlineTag() {
        return false;
    }

    @Override
    public String getName() {
        return "java";
    }

    @Override
    public String toString(List<? extends DocTree> tags, Element element) {
        return tags.stream()
                .map(t -> ((UnknownBlockTagTree) t).getContent().toString().strip())
                .map(v -> "<dl class=\"notes\"><dt>Versión de Java:</dt><dd><span class=\"java-badge\">Java " + v
                        + "+</span></dd></dl>")
                .collect(Collectors.joining());
    }
}
