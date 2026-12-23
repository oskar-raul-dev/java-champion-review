package dev.raul.oskar.learning.java.livecoding;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * La repregunta "¿y si no cabe en memoria?": leer línea por línea (memoria proporcional a las claves, no al archivo)
 * y, si ni las claves caben, particionar por hash en P archivos o tareas, procesar cada una por separado y juntar.
 * Es map-reduce a mano: la misma clave siempre cae en la misma partición, así que las parciales no se pisan.
 */
public final class BigFile {

    private BigFile() {
    }

    /**
     * Ventas por SKU de un CSV {@code orderId,sku,cents}, en streaming. Las líneas mal formadas se cuentan aparte en
     * la clave {@code "<inválidas>"} en lugar de tumbar el proceso a la mitad de un archivo de 10 GB.
     */
    public static Map<String, Long> salesBySku(Path csv) throws IOException {
        Map<String, Long> totals = new TreeMap<>();
        try (BufferedReader reader = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                accumulate(totals, line);
            }
        }
        return totals;
    }

    /** En qué partición cae una clave: {@code floorMod}, porque {@code hashCode} puede ser negativo. */
    public static int partitionOf(String key, int partitions) {
        return Math.floorMod(key.hashCode(), partitions);
    }

    /** Map-reduce: cada partición se suma por separado (en otra máquina u otro hilo) y luego se juntan. */
    public static Map<String, Long> salesBySkuPartitioned(List<String> lines, int partitions) {
        List<List<String>> buckets = new ArrayList<>();
        for (int p = 0; p < partitions; p++) {
            buckets.add(new ArrayList<>());
        }
        for (String line : lines) {
            String[] cols = line.split(",", -1);
            String key = cols.length == 3 ? cols[1] : "<inválidas>";
            buckets.get(partitionOf(key, partitions)).add(line); // fase map: repartir
        }
        Map<String, Long> merged = new TreeMap<>();
        for (List<String> bucket : buckets) {
            Map<String, Long> partial = new HashMap<>(); // fase reduce: cada partición sola
            bucket.forEach(line -> accumulate(partial, line));
            partial.forEach((k, v) -> merged.merge(k, v, Long::sum)); // sin choques: cada clave vive en una partición
        }
        return merged;
    }

    private static void accumulate(Map<String, Long> totals, String line) {
        String[] cols = line.split(",", -1);
        try {
            if (cols.length != 3) {
                throw new NumberFormatException("columnas: " + cols.length);
            }
            totals.merge(cols[1].trim(), Long.parseLong(cols[2].trim()), Long::sum);
        } catch (NumberFormatException e) {
            totals.merge("<inválidas>", 1L, Long::sum);
        }
    }
}
