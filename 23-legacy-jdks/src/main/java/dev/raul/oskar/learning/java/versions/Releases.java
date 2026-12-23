package dev.raul.oskar.learning.java.versions;

/**
 * El modelo de releases desde 10: una versión cada seis meses (marzo y septiembre) y una LTS cada tanto: 11 (2018),
 * 17 (2021) y desde entonces cada dos años (21, 25, 29…). Antes de 17 las LTS iban cada tres años.
 */
public final class Releases {

    private Releases() {
    }

    public static boolean isLts(int feature) {
        if (feature == 8 || feature == 11) {
            return true;
        }
        return feature >= 17 && (feature - 17) % 4 == 0;
    }

    /** El año de salida de una versión mayor posterior a 9: 10 en marzo de 2018 y dos por año desde entonces. */
    public static int releaseYear(int feature) {
        if (feature < 10) {
            throw new IllegalArgumentException("antes de 10 no había calendario fijo");
        }
        return 2018 + (feature - 10) / 2;
    }
}
