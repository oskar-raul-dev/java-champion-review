package dev.raul.oskar.learning.java.servlets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ErrorPage;

/**
 * Tomcat embebido, como lo arranca Spring Boot: un {@code Connector} (HTTP en un puerto) que entrega a un
 * {@code Engine}, que elige un {@code Host}, que elige un {@code Context} (la aplicación), que elige el servlet; entre
 * medio, las {@code Valve} (los "filtros" de Tomcat). Aquí: puerto libre, un contexto y el {@link ShopInitializer}.
 */
public final class EmbeddedTomcat implements AutoCloseable {

    // Tomcat registra por JUL: solo los avisos (referencias fuertes para que no se recolecten los loggers)
    private static final Logger CATALINA = Logger.getLogger("org.apache.catalina");
    private static final Logger COYOTE = Logger.getLogger("org.apache.coyote");
    private static final Logger TOMCAT_UTIL = Logger.getLogger("org.apache.tomcat");
    // Los detectores de fugas al detener la aplicación (pensados para redespliegues en un Tomcat compartido); con
    // exec:java, el de JDBC no encuentra su clase por el classloader de Maven y avisa sin motivo
    private static final Logger LEAK_DETECTION = Logger.getLogger("org.apache.catalina.loader.WebappClassLoaderBase");

    static {
        CATALINA.setLevel(Level.WARNING);
        COYOTE.setLevel(Level.WARNING);
        TOMCAT_UTIL.setLevel(Level.WARNING);
        LEAK_DETECTION.setLevel(Level.SEVERE);
    }

    private final Tomcat tomcat = new Tomcat();
    private final Logger contextLog;
    private final Path baseDir;

    public EmbeddedTomcat() throws IOException {
        baseDir = Files.createTempDirectory("tomcat");
        tomcat.setBaseDir(baseDir.toString());
        tomcat.setPort(0); // un puerto libre
        tomcat.getConnector();
        Context ctx = tomcat.addContext("", baseDir.toString());
        // El contenedor registra en SEVERE cada excepción de un servlet; aquí la muestra la página de error. Va después
        // de addContext porque Tomcat fija ahí el nivel de este logger.
        contextLog = Logger.getLogger("org.apache.catalina.core.ContainerBase.[Tomcat].[localhost].[/]");
        contextLog.setLevel(Level.OFF);
        if (ctx instanceof StandardContext standard) {
            // Los detectores de fugas de ThreadLocal y RMI usan reflexión profunda sobre java.base: sin
            // --add-opens (encapsulamiento fuerte desde 17, lección modules) solo avisan. Aquí no hacen falta.
            standard.setClearReferencesThreadLocals(false);
            standard.setClearReferencesRmiTargets(false);
        }
        ctx.addServletContainerInitializer(new ShopInitializer(), null);
        ErrorPage onException = new ErrorPage();
        onException.setExceptionType(Throwable.class.getName());
        onException.setLocation("/error");
        ctx.addErrorPage(onException);
    }

    /** Arranca y devuelve el puerto. */
    public int start() throws LifecycleException {
        tomcat.start();
        return tomcat.getConnector().getLocalPort();
    }

    @Override
    public void close() throws LifecycleException {
        tomcat.stop();
        tomcat.destroy();
    }
}
