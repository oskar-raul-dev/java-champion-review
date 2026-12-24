package dev.raul.oskar.learning.java.taskviewer;

import java.util.Locale;

/** Una tarea del almacén. Es el dato del visor que las tres lecciones de {@code 10-gui} resuelven con su toolkit. */
public record ShopTask(int id, String title, Status status, int minutes) {

    public enum Status {
        PENDING("Pendiente"), IN_PROGRESS("En curso"), DONE("Hecha");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** El filtro del visor: el texto aparece en el título o en el estado, sin distinguir mayúsculas. */
    public boolean matches(String text) {
        String query = text.strip().toLowerCase(Locale.ROOT);
        return title.toLowerCase(Locale.ROOT).contains(query)
                || status.toString().toLowerCase(Locale.ROOT).contains(query);
    }
}
