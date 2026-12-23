package dev.raul.oskar.learning.java.victims;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Víctima "OOM de metaspace": como un servidor de aplicaciones que redespliega sin soltar el classloader anterior.
 * Cada "despliegue" carga {@link Plugin} con un classloader nuevo y lo guarda en una lista estática; la clase y su
 * loader nunca se descargan. Con {@code -XX:MaxMetaspaceSize=32m} termina en {@code OutOfMemoryError: Metaspace}.
 */
public final class MetaspaceLeak {

    /** La clase que se carga una y otra vez, cada vez con otro loader. */
    public static final class Plugin {
    }

    static final List<Class<?>> DEPLOYED = new ArrayList<>();

    private MetaspaceLeak() {
    }

    public static void main(String[] args) {
        byte[] bytes = classBytes(Plugin.class);
        Victim.ready("metaspaceleak");
        for (int deploy = 0; ; deploy++) {
            DEPLOYED.add(new DeployLoader().define(Plugin.class.getName(), bytes));
            if (deploy % 10_000 == 0) {
                System.out.println("despliegues: " + deploy);
            }
        }
    }

    private static byte[] classBytes(Class<?> type) {
        String resource = type.getName().replace('.', '/') + ".class";
        try (InputStream in = type.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("no encuentro " + resource);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Un loader por despliegue: la misma clase, cargada por otro loader, es otra clase para la JVM. */
    private static final class DeployLoader extends ClassLoader {

        DeployLoader() {
            super(null); // sin padre de la app: así no delega y define su propia copia
        }

        Class<?> define(String name, byte[] bytes) {
            return defineClass(name, bytes, 0, bytes.length);
        }
    }
}
