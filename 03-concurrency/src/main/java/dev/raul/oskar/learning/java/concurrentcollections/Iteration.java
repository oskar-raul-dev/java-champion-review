package dev.raul.oskar.learning.java.concurrentcollections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Iterar mientras otro hilo escribe. {@code Collections.synchronizedList} sincroniza cada operación, pero iterar son
 * muchas operaciones: sin {@code synchronized (lista)} alrededor, el iterador fail-fast lanza
 * {@code ConcurrentModificationException}. Las colecciones concurrentes iteran sin lanzar: {@link CopyOnWriteArrayList}
 * sobre una foto del momento y {@link ConcurrentHashMap} con iteradores "débilmente consistentes".
 */
public final class Iteration {

    private Iteration() {
    }

    /** Itera una lista mientras un hilo agrega; devuelve la excepción que salió, o {@code null}. */
    public static Throwable iterateWhileWriting(List<Integer> list, boolean lockWhileIterating) throws InterruptedException {
        for (int i = 0; i < 1_000; i++) {
            list.add(i);
        }
        AtomicBoolean stop = new AtomicBoolean();
        Thread writer = new Thread(() -> {
            int i = 0;
            while (!stop.get()) {
                list.add(i++);
                if (list.size() > 100_000) {
                    list.subList(0, 50_000).clear(); // que no crezca sin límite
                }
            }
        });
        writer.start();
        try {
            for (int round = 0; round < 200; round++) {
                long sum = 0;
                if (lockWhileIterating) {
                    synchronized (list) { // lo que pide el Javadoc de synchronizedList
                        for (int value : list) {
                            sum += value;
                        }
                    }
                } else {
                    for (int value : list) {
                        sum += value;
                    }
                }
                if (sum < 0) {
                    throw new AssertionError("imposible");
                }
            }
            return null;
        } catch (RuntimeException e) {
            return e;
        } finally {
            stop.set(true);
            writer.join();
        }
    }

    public static List<Integer> synchronizedList() {
        return Collections.synchronizedList(new ArrayList<>());
    }

    /** La foto: lo que se agregue durante la iteración no aparece en ella. */
    public static int snapshotSize(CopyOnWriteArrayList<String> list) {
        int seen = 0;
        for (String s : list) {
            list.add(s + "'"); // permitido: escribe en un arreglo nuevo, el iterador sigue con el viejo
            seen++;
        }
        return seen;
    }

    /** {@code ConcurrentHashMap} no acepta {@code null}: un {@code get} que devuelve {@code null} solo significa "no está". */
    public static void putNull(Map<String, String> map) {
        map.put("CAF-0001", null);
    }
}
