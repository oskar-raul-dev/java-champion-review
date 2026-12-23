package dev.raul.oskar.learning.java.jvm25;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Memoria fuera del heap a la vieja usanza, con {@code sun.misc.Unsafe}: desde 24 (JEP 498) avisa en runtime la
 * primera vez, y con {@code --sun-misc-unsafe-memory-access=deny} ya no funciona. El reemplazo es la FFM API (lección
 * {@code ffm}). Se usa por reflexión para que javac no avise al compilar ("internal proprietary API"): el aviso que
 * importa aquí es el de runtime.
 */
public final class UnsafeMemory {

    private UnsafeMemory() {
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field field = unsafeClass.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        Object unsafe = field.get(null);
        Method allocate = unsafeClass.getMethod("allocateMemory", long.class);
        Method put = unsafeClass.getMethod("putLong", long.class, long.class);
        Method get = unsafeClass.getMethod("getLong", long.class);
        Method free = unsafeClass.getMethod("freeMemory", long.class);
        try {
            long address = (long) allocate.invoke(unsafe, 8L);
            put.invoke(unsafe, address, 42L);
            System.out.println("leído fuera del heap: " + get.invoke(unsafe, address));
            free.invoke(unsafe, address);
        } catch (java.lang.reflect.InvocationTargetException e) {
            System.out.println("Unsafe rechazado: " + e.getCause());
        }
    }
}
