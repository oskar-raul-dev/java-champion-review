package dev.raul.oskar.learning.java.victims;

/**
 * Índice de las apps víctima de {@code 22-cli-labs}. Cada una es un {@code main} que se corre desde la línea de
 * comandos con las clases compiladas ({@code ./mvnw -q -f 22-cli-labs/pom.xml compile}) y los flags del síntoma que se
 * quiere ver; las recetas están en {@code tutorials/05-clidebug/README.md}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("""
                Apps víctima (java -cp 22-cli-labs/target/classes dev.raul.oskar.learning.java.victims.<Clase>):
                  BuggyCheckout         un total mal calculado, para depurar con jdb
                  Deadlock              dos hilos bloqueados para siempre (CPU baja)
                  Contention            50 hilos en un mismo synchronized (lento, CPU baja)
                  CpuHog                un hilo al 100 % de CPU
                  HeapLeak [rps]        sesiones en un mapa estático: fuga lenta y OOM de heap (-Xmx64m)
                  MetaspaceLeak         un classloader por despliegue: OOM de metaspace (-XX:MaxMetaspaceSize=32m)
                  DirectLeak            búferes directos retenidos: OOM de memoria directa (-XX:MaxDirectMemorySize=32m)
                  FdLeak [por segundo]  archivos sin cerrar: Too many open files (ulimit -n 256)
                  PinnedVirtualThreads  hilos virtuales fijados por synchronized (-Djdk.tracePinnedThreads=full)""");
    }
}
