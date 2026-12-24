package dev.raul.oskar.learning.java.platform;

import java.lang.module.ModuleFinder;
import java.lang.module.ModuleReference;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Los módulos {@code java.*} del JDK 21 y dónde se ven en el curso: ninguno se queda sin visitar. */
public final class JdkModules {

    private static final Map<String, String> VISITS = new TreeMap<>(Map.ofEntries(
            Map.entry("java.base", "todo el curso"),
            Map.entry("java.compiler", "annotationprocessing, codegen"),
            Map.entry("java.datatransfer", "awt"),
            Map.entry("java.desktop", "imaging, sound, awt, swing"),
            Map.entry("java.instrument", "agents"),
            Map.entry("java.logging", "logging"),
            Map.entry("java.management", "platform, clidiagnostics"),
            Map.entry("java.management.rmi", "platform"),
            Map.entry("java.naming", "platform"),
            Map.entry("java.net.http", "networking"),
            Map.entry("java.prefs", "platform (solo la guía)"),
            Map.entry("java.rmi", "platform"),
            Map.entry("java.scripting", "platform"),
            Map.entry("java.se", "modules: agrupa a los demás"),
            Map.entry("java.security.jgss", "platform (solo la guía): Kerberos"),
            Map.entry("java.security.sasl", "platform (solo la guía): autenticación de LDAP y correo"),
            Map.entry("java.smartcardio", "platform (solo la guía): tarjetas con chip"),
            Map.entry("java.sql", "persistence, dataaccess"),
            Map.entry("java.sql.rowset", "platform"),
            Map.entry("java.transaction.xa", "persistence"),
            Map.entry("java.xml", "xmltext"),
            Map.entry("java.xml.crypto", "platform (solo la guía): firmar XML")));

    /** Los que quitó Java 11 (JEP 320) y quién los sustituye. */
    public static final Map<String, String> REMOVED = Map.of(
            "java.xml.ws", "jakarta.xml.ws (JAX-WS)",
            "java.xml.bind", "jakarta.xml.bind (JAXB)",
            "java.activation", "jakarta.activation",
            "java.xml.ws.annotation", "jakarta.annotation (@PostConstruct)",
            "java.corba", "nada: CORBA se fue",
            "java.transaction", "jakarta.transaction (JTA)");

    private JdkModules() {
    }

    /** Los que trae esta JVM. {@code ModuleLayer.boot()} daría solo los que se cargaron. */
    public static List<String> standard() {
        return ModuleFinder.ofSystem().findAll().stream()
                .map(ModuleReference::descriptor)
                .map(descriptor -> descriptor.name())
                .filter(name -> name.startsWith("java."))
                .sorted()
                .toList();
    }

    public static Map<String, String> visits() {
        return Map.copyOf(VISITS);
    }
}
