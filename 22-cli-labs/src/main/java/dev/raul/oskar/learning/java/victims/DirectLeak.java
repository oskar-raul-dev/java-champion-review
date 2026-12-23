package dev.raul.oskar.learning.java.victims;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Víctima "OOM de memoria directa": búferes de NIO fuera del heap que se guardan y nunca se sueltan (el patrón de un
 * cliente HTTP o de Netty mal usado). El heap casi no se mueve; con {@code -XX:MaxDirectMemorySize=32m} termina en
 * {@code OutOfMemoryError: Cannot reserve … bytes of direct buffer memory}.
 */
public final class DirectLeak {

    static final List<ByteBuffer> BUFFERS = new ArrayList<>();

    private DirectLeak() {
    }

    public static void main(String[] args) {
        Victim.ready("directleak");
        while (true) {
            BUFFERS.add(ByteBuffer.allocateDirect(1024 * 1024));
        }
    }
}
