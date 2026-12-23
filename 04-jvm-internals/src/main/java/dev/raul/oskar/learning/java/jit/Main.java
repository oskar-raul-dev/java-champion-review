package dev.raul.oskar.learning.java.jit;

/** Recorrido de la lección {@code jit}: corre un experimento de {@link JitLab} en esta misma JVM. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        JitLab.main(new String[] {"ea"});
        System.out.println("Míralo por dentro: java -XX:+PrintCompilation -cp 04-jvm-internals/target/classes "
                + JitLab.class.getName() + " hot");
    }
}
