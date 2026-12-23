package dev.raul.oskar.learning.java.codegen;

import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.SourceVersion;

/**
 * Lo que hay que generar, sin decir cómo: la entrada común de todos los generadores de la lección.
 *
 * <p>Valida los nombres al construirse. Un generador recibe datos de fuera (un esquema, una tabla), y sin esta revisión
 * un nombre como {@code "int x; //"} acabaría dentro del código.
 */
public record RecordSpec(String packageName, String name, List<Field> fields) {

    private static final Set<String> TYPES = Set.of("String", "int", "long", "boolean");

    public RecordSpec {
        if (!SourceVersion.isName(packageName)) {
            throw new IllegalArgumentException("Paquete inválido: " + packageName);
        }
        requireIdentifier(name);
        fields = List.copyOf(fields);
    }

    public record Field(String type, String name) {
        public Field {
            if (!TYPES.contains(type)) {
                throw new IllegalArgumentException("Tipo no admitido: " + type);
            }
            requireIdentifier(name);
        }

        /** FreeMarker y Velocity leen propiedades con {@code getX()}; un record no las tiene. */
        Map<String, String> asMap() {
            return Map.of("type", type, "name", name);
        }
    }

    public String qualifiedName() {
        return packageName + "." + name;
    }

    /** El modelo que reciben las plantillas. */
    Map<String, Object> asMap() {
        return Map.of("packageName", packageName, "name", name, "fields", fields.stream().map(Field::asMap).toList());
    }

    /** {@code isIdentifier} acepta palabras reservadas; {@code isKeyword} las descarta. */
    private static void requireIdentifier(String name) {
        if (!SourceVersion.isIdentifier(name) || SourceVersion.isKeyword(name)) {
            throw new IllegalArgumentException("Nombre inválido: " + name);
        }
    }
}
