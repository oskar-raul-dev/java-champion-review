package dev.raul.oskar.learning.java.annotationprocessing.processor;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import javax.tools.Diagnostic;
import javax.tools.StandardLocation;

/**
 * Junta todas las clases con {@link Provides} y escribe un {@code META-INF/services/<servicio>} por cada servicio.
 *
 * <p>Es un procesador <em>aggregating</em>: un archivo depende de muchos elementos. Por eso acumula en cada ronda y
 * escribe solo en la última.
 */
@SupportedAnnotationTypes(ServiceProcessor.PROVIDES)
public final class ServiceProcessor extends AbstractProcessor {

    static final String PROVIDES = "dev.raul.oskar.learning.java.annotationprocessing.processor.Provides";

    /** Servicio → proveedores, ordenados: el archivo sale igual en cada compilación. */
    private final Map<String, Set<String>> providers = new TreeMap<>();
    private final List<Element> origins = new ArrayList<>();

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment round) {
        for (Element element : round.getElementsAnnotatedWith(Provides.class)) {
            collect((TypeElement) element);
        }
        if (round.processingOver() && !round.errorRaised()) {
            providers.forEach(this::write);
        }
        return true;
    }

    private void collect(TypeElement provider) {
        for (AnnotationMirror mirror : provider.getAnnotationMirrors()) {
            if (!((TypeElement) mirror.getAnnotationType().asElement()).getQualifiedName().contentEquals(PROVIDES)) {
                continue;
            }
            // provider.getAnnotation(Provides.class).value() lanzaría MirroredTypeException: no hay Class que cargar
            AnnotationValue value = mirror.getElementValues().values().iterator().next();
            if (!(value.getValue() instanceof DeclaredType service)) {
                error("@Provides necesita una interfaz o clase", provider, mirror);
            } else if (isValid(provider, mirror, service)) {
                var elements = processingEnv.getElementUtils();
                // el nombre binario (Outer$Inner), que es el que entiende ServiceLoader
                providers.computeIfAbsent(elements.getBinaryName((TypeElement) service.asElement()).toString(),
                        k -> new TreeSet<>()).add(elements.getBinaryName(provider).toString());
                origins.add(provider);
            }
        }
    }

    private boolean isValid(TypeElement provider, AnnotationMirror mirror, TypeMirror service) {
        var types = processingEnv.getTypeUtils();
        if (!types.isSubtype(types.erasure(provider.asType()), types.erasure(service))) {
            error(provider.getSimpleName() + " no implementa " + service, provider, mirror);
            return false;
        }
        boolean instantiable = provider.getKind().isClass() && !provider.getModifiers().contains(Modifier.ABSTRACT)
                && ElementFilter.constructorsIn(provider.getEnclosedElements()).stream()
                        .anyMatch(c -> c.getParameters().isEmpty() && c.getModifiers().contains(Modifier.PUBLIC));
        if (!instantiable) {
            error(provider.getSimpleName() + " necesita ser concreta y tener un constructor público sin parámetros",
                    provider, mirror);
        }
        return instantiable;
    }

    /** Con el {@code AnnotationMirror}, el error se subraya en la anotación y no en la clase. */
    private void error(String message, Element element, AnnotationMirror mirror) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, message, element, mirror);
    }

    private void write(String service, Set<String> names) {
        try (Writer out = processingEnv.getFiler().createResource(StandardLocation.CLASS_OUTPUT, "",
                "META-INF/services/" + service, origins.toArray(Element[]::new)).openWriter()) {
            out.write(String.join("\n", names) + "\n");
        } catch (IOException e) {
            processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, "No se pudo escribir " + service + ": " + e.getMessage());
        }
    }
}
