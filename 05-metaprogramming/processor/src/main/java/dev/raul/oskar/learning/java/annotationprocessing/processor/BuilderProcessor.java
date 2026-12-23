package dev.raul.oskar.learning.java.annotationprocessing.processor;

import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedOptions;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.RecordComponentElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;

/**
 * Genera un builder por cada record con {@link GenerateBuilder}.
 *
 * <p>Es un procesador <em>isolating</em>: cada archivo generado depende de un solo elemento anotado. Trabaja con el
 * modelo del compilador ({@code javax.lang.model}), no con reflexión: las clases todavía no existen.
 */
@SupportedAnnotationTypes("dev.raul.oskar.learning.java.annotationprocessing.processor.GenerateBuilder")
@SupportedOptions(BuilderProcessor.SUFFIX_OPTION)
public final class BuilderProcessor extends AbstractProcessor {

    /** Se pasa a javac con {@code -Ashop.builder.suffix=Maker}. */
    public static final String SUFFIX_OPTION = "shop.builder.suffix";

    /** Sin esto (o {@code @SupportedSourceVersion}), se supone Java 6 y javac avisa en cada compilación. */
    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment round) {
        for (Element element : round.getElementsAnnotatedWith(GenerateBuilder.class)) {
            if (isValid(element)) {
                write((TypeElement) element);
            }
        }
        return true; // la anotación es nuestra: ningún otro procesador la recibe
    }

    /** Reporta todos los errores posibles, cada uno en su elemento, en lugar de lanzar una excepción. */
    private boolean isValid(Element element) {
        if (element.getKind() != ElementKind.RECORD) {
            error("@GenerateBuilder solo se puede usar en un record", element);
            return false;
        }
        boolean valid = true;
        if (!((TypeElement) element).getTypeParameters().isEmpty()) {
            error("@GenerateBuilder no admite records genéricos", element);
            valid = false;
        }
        for (Element e = element; e.getKind() != ElementKind.PACKAGE; e = e.getEnclosingElement()) {
            if (e.getModifiers().contains(Modifier.PRIVATE)) {
                error("El builder no puede ver " + e.getSimpleName() + ": es private", element);
                valid = false;
            }
        }
        return valid;
    }

    private void error(String message, Element element) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, message, element);
    }

    private void write(TypeElement type) {
        String packageName = processingEnv.getElementUtils().getPackageOf(type).getQualifiedName().toString();
        String recordName = type.getQualifiedName().toString();
        // Order.Line → Order_LineBuilder: el builder es siempre una clase de primer nivel
        String relative = packageName.isEmpty() ? recordName : recordName.substring(packageName.length() + 1);
        String suffix = processingEnv.getOptions().getOrDefault(SUFFIX_OPTION, "Builder");
        String builderName = relative.replace('.', '_') + suffix;
        String qualified = packageName.isEmpty() ? builderName : packageName + "." + builderName;
        // El tercer argumento (originating element) dice de qué fuente sale: lo usan los builds incrementales
        try (Writer out = processingEnv.getFiler().createSourceFile(qualified, type).openWriter()) {
            out.write(source(packageName, recordName, builderName, type.getRecordComponents()));
        } catch (IOException e) {
            error("No se pudo generar " + qualified + ": " + e.getMessage(), type);
        }
    }

    private String source(String packageName, String recordName, String builderName,
            List<? extends RecordComponentElement> components) {
        String required = components.stream().filter(c -> defaultValue(c.asType()) == null)
                .map(c -> '"' + c.getSimpleName().toString() + '"').collect(Collectors.joining(", "));
        StringBuilder code = new StringBuilder();
        if (!packageName.isEmpty()) {
            code.append("package ").append(packageName).append(";\n\n");
        }
        code.append("/** Generado por BuilderProcessor a partir de ").append(recordName).append(". No editar. */\n")
                .append("public final class ").append(builderName).append(" {\n\n")
                .append("    private final java.util.Set<String> missing$ = new java.util.LinkedHashSet<>(java.util.List.of(")
                .append(required).append("));\n");
        for (RecordComponentElement c : components) {
            String initial = defaultValue(c.asType());
            code.append("    private ").append(c.asType()).append(' ').append(c.getSimpleName())
                    .append(initial == null ? "" : " = " + initial).append(";\n");
        }
        for (RecordComponentElement c : components) {
            String name = c.getSimpleName().toString();
            code.append("\n    public ").append(builderName).append(' ').append(name).append('(').append(c.asType())
                    .append(' ').append(name).append(") {\n")
                    .append("        this.").append(name).append(" = ").append(name).append(";\n")
                    .append("        missing$.remove(\"").append(name).append("\");\n")
                    .append("        return this;\n    }\n");
        }
        String arguments = components.stream().map(c -> "this." + c.getSimpleName()).collect(Collectors.joining(", "));
        return code.append("\n    public ").append(recordName).append(" build() {\n")
                .append("        if (!missing$.isEmpty()) {\n")
                .append("            throw new IllegalStateException(\"Faltan: \" + missing$);\n        }\n")
                .append("        return new ").append(recordName).append('(').append(arguments).append(");\n    }\n}\n")
                .toString();
    }

    /** El valor inicial de un componente opcional, o {@code null} si es obligatorio. */
    private String defaultValue(TypeMirror type) {
        if (isErasure(type, "java.util.Optional")) {
            return "java.util.Optional.empty()";
        }
        return isErasure(type, "java.util.List") ? "java.util.List.of()" : null;
    }

    /** Compara tipos con {@code Types}: los {@code TypeMirror} no se comparan con {@code equals}. */
    private boolean isErasure(TypeMirror type, String className) {
        var types = processingEnv.getTypeUtils();
        TypeElement expected = processingEnv.getElementUtils().getTypeElement(className);
        return types.isSameType(types.erasure(type), types.erasure(expected.asType()));
    }
}
