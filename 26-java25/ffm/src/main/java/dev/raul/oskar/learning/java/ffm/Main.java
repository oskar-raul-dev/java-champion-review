package dev.raul.oskar.learning.java.ffm;

import java.util.Arrays;

/** Recorrido de la lección {@code ffm}: memoria fuera del heap y dos funciones de libc, sin JNI. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Throwable {
        System.out.println("suma fuera del heap: " + OffHeap.sum(1, 2, 3, 4));
        System.out.println("struct point: " + OffHeap.point(3, 4));
        System.out.println("strlen(\"Tienda\") = " + Libc.strlen("Tienda"));
        System.out.println("qsort: " + Arrays.toString(Libc.qsort(5, 3, 9, 1, 7)));
    }
}
