package dev.raul.oskar.learning.java.codegen;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.lang.model.element.Modifier;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

/** El mismo record, emitido como fuente de cuatro formas. */
public final class SourceGenerators {

    private SourceGenerators() {
    }

    /** Con un text block: sin dependencias y legible, mientras no haya condiciones ni imports que calcular. */
    public static String textBlock(RecordSpec spec) {
        String components = spec.fields().stream().map(f -> f.type() + " " + f.name()).collect(Collectors.joining(", "));
        return """
                package %s;

                public record %s(%s) {
                }
                """.formatted(spec.packageName(), spec.name(), components);
    }

    /** Con JavaPoet: un modelo de Java, no texto. Los imports, la sangría y el escape de literales salen solos. */
    public static String javaPoet(RecordSpec spec) {
        MethodSpec.Builder components = MethodSpec.constructorBuilder();
        for (RecordSpec.Field field : spec.fields()) {
            components.addParameter(ParameterSpec.builder(typeName(field.type()), field.name()).build());
        }
        // $S escapa el literal; $T escribe el tipo y su import; $N, un nombre ya definido; $L, tal cual
        MethodSpec describe = MethodSpec.methodBuilder("describe").addModifiers(Modifier.PUBLIC).returns(String.class)
                .addStatement("return $T.join($S, $S, toString())", String.class, " \"→\" ", spec.name()).build();
        TypeSpec type = TypeSpec.recordBuilder(spec.name()).addModifiers(Modifier.PUBLIC)
                .recordConstructor(components.build()).addMethod(describe).build();
        return JavaFile.builder(spec.packageName(), type).skipJavaLangImports(true).indent("    ").build().toString();
    }

    private static TypeName typeName(String type) {
        return switch (type) {
            case "int" -> TypeName.INT;
            case "long" -> TypeName.LONG;
            case "boolean" -> TypeName.BOOLEAN;
            default -> ClassName.get(String.class);
        };
    }

    /** Con FreeMarker: la plantilla vive en un archivo, y una variable que falta es un error. */
    public static String freeMarker(RecordSpec spec) {
        return freeMarker("record.ftl", spec.asMap());
    }

    static String freeMarker(String template, Object model) {
        Configuration config = new Configuration(Configuration.VERSION_2_3_34);
        config.setClassForTemplateLoading(SourceGenerators.class, "/codegen");
        config.setDefaultEncoding("UTF-8");
        config.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        config.setLogTemplateExceptions(false);
        StringWriter out = new StringWriter();
        try {
            config.getTemplate(template).process(model, out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (TemplateException e) {
            throw new IllegalArgumentException(e.getMessageWithoutStackTop(), e);
        }
        return out.toString();
    }

    /** Con Velocity: por defecto, una referencia que falta se queda escrita tal cual ({@code $name}). */
    public static String velocity(RecordSpec spec, boolean strict) {
        return velocity("codegen/record.vm", spec.asMap(), strict);
    }

    static String velocity(String template, Map<String, Object> model, boolean strict) {
        VelocityEngine engine = new VelocityEngine();
        engine.setProperty("resource.loaders", "classpath");
        engine.setProperty("resource.loader.classpath.class",
                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        engine.setProperty("runtime.strict_mode.enable", strict);
        StringWriter out = new StringWriter();
        engine.getTemplate(template, "UTF-8").merge(new VelocityContext(new HashMap<>(model)), out);
        return out.toString();
    }
}
