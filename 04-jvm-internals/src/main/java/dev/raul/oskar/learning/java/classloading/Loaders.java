package dev.raul.oskar.learning.java.classloading;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * La jerarquía de classloaders y cómo cambiar la delegación. Por defecto se pregunta primero al padre
 * (<em>parent-first</em>): así nadie puede reemplazar {@code java.lang.String}. Los contenedores como Tomcat invierten
 * el orden para las clases de cada aplicación (<em>child-first</em>), para que dos apps usen versiones distintas de la
 * misma librería.
 */
public final class Loaders {

    private Loaders() {
    }

    /** La cadena de padres de un classloader, hasta el bootstrap ({@code null}). */
    public static List<String> chain(ClassLoader loader) {
        List<String> names = new ArrayList<>();
        for (ClassLoader l = loader; l != null; l = l.getParent()) {
            names.add(l.getName() != null ? l.getName() : l.getClass().getSimpleName());
        }
        names.add("bootstrap");
        return names;
    }

    /** Un classloader que busca primero en sus propias rutas y después en el padre, salvo para las clases del JDK. */
    public static final class ChildFirst extends URLClassLoader {

        public ChildFirst(String name, Path directory, ClassLoader parent) throws IOException {
            super(name, new URL[] {directory.toUri().toURL()}, parent);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (getClassLoadingLock(name)) {
                Class<?> c = findLoadedClass(name);
                if (c == null && !name.startsWith("java.")) {
                    try {
                        c = findClass(name); // primero aquí…
                    } catch (ClassNotFoundException ignored) {
                        // …y si no está, se delega al padre
                    }
                }
                if (c == null) {
                    c = super.loadClass(name, false);
                }
                if (resolve) {
                    resolveClass(c);
                }
                return c;
            }
        }
    }
}
