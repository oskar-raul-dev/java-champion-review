package dev.raul.oskar.learning.java.versions;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Programas mínimos, cada uno con una API o un comportamiento que cambió entre LTS. Son fuentes de Java 8 (sin
 * {@code var} ni nada posterior) para que compilen en todas las JDK hasta donde la API exista.
 */
public final class Probes {

    /** Nombre de la clase → código fuente. */
    public static final Map<String, String> SOURCES = new LinkedHashMap<>();

    static {
        SOURCES.put("Jaxb", """
                public class Jaxb {
                    public static void main(String[] a) {
                        System.out.println(javax.xml.bind.DatatypeConverter.printHexBinary(new byte[] {1, 2}));
                    }
                }
                """); // JAXB: en el JDK hasta 10, removido en 11 (JEP 320)
        SOURCES.put("Base64Old", """
                public class Base64Old {
                    public static void main(String[] a) {
                        System.out.println(new sun.misc.BASE64Encoder().encode("hola".getBytes()));
                    }
                }
                """); // API interna, removida en 9; el reemplazo es java.util.Base64 [8]
        SOURCES.put("Nashorn", """
                public class Nashorn {
                    public static void main(String[] a) throws Exception {
                        javax.script.ScriptEngine e = new javax.script.ScriptEngineManager().getEngineByName("nashorn");
                        System.out.println(e == null ? "sin nashorn" : String.valueOf(e.eval("1 + 1")));
                    }
                }
                """); // Nashorn: llegó en 8, deprecado en 11, removido en 15 (JEP 372)
        SOURCES.put("DeepReflection", """
                public class DeepReflection {
                    public static void main(String[] a) throws Exception {
                        java.lang.reflect.Field f = String.class.getDeclaredField("value");
                        f.setAccessible(true);
                        System.out.println("abierto");
                    }
                }
                """); // libre en 8, aviso en 9–15, prohibido en 16–17 (JEP 396, JEP 403)
        SOURCES.put("ThreadStop", """
                public class ThreadStop {
                    public static void main(String[] a) throws Exception {
                        Thread t = new Thread(() -> { while (true) { } });
                        t.setDaemon(true);
                        t.start();
                        t.stop();
                        System.out.println("detenido");
                    }
                }
                """); // Thread.stop lanza UnsupportedOperationException desde 20
        SOURCES.put("SecMgr", """
                public class SecMgr {
                    public static void main(String[] a) {
                        System.setSecurityManager(new SecurityManager());
                        System.out.println("instalado");
                    }
                }
                """); // SecurityManager: deprecado en 17 (JEP 411), desactivado por defecto en 18, sin soporte en 24 (JEP 486)
    }

    private Probes() {
    }
}
