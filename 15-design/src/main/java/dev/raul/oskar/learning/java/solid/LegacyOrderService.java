package dev.raul.oskar.learning.java.solid;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * El {@code OrderService} "de antes", escrito como en muchos proyectos. Funciona, y viola los cinco principios:
 *
 * <ul>
 *   <li><b>SRP</b>: valida, calcula precios, guarda, notifica y registra; cinco razones para cambiar.</li>
 *   <li><b>OCP</b>: un tipo de cliente nuevo obliga a editar el {@code if/else} de {@link #place}.</li>
 *   <li><b>LSP</b>: {@link #ORDERS} expone una lista mutable que otros pueden tratar como inmutable (y al revés).</li>
 *   <li><b>ISP</b>: quien solo quiere el total tiene que crear el servicio entero, con su base y su correo.</li>
 *   <li><b>DIP</b>: crea sus dependencias ({@code LocalDate.now()}, el mapa estático, el "SMTP"); no se pueden
 *       sustituir en una prueba.</li>
 * </ul>
 *
 * <p>Los dos únicos cambios hechos antes de probarlo son <em>seams</em> (Feathers): {@link #today()} y {@link #log}
 * son métodos {@code protected} que una prueba sobrescribe en una subclase para fijar la fecha y callar el log, sin
 * cambiar el comportamiento. Por eso la clase no es {@code final}.
 *
 * <p>Fuera de eso no se toca: es el punto de partida de las pruebas de caracterización ({@code SolidTest.Characterization}) y del
 * refactor ({@link OrderPlacement}). Tiene un error a propósito: el descuento de los martes se aplica también a los
 * empleados, que ya tienen el suyo. Las pruebas de caracterización lo fijan tal como está.
 */
public class LegacyOrderService {

    static final Map<String, Long> ORDERS = new HashMap<>(); // "la base": estado global
    static final List<String> SENT_MAILS = new ArrayList<>(); // "el SMTP"
    private static int nextId = 1;

    /** Devuelve el id del pedido o lanza {@link IllegalArgumentException} si no es válido. */
    public String place(String customerType, String email, long unitCents, int quantity) {
        // validación
        if (quantity <= 0) {
            throw new IllegalArgumentException("cantidad inválida: " + quantity);
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("email inválido: " + email);
        }
        // precios
        long total = unitCents * quantity;
        if (customerType.equals("VIP")) {
            total = total * 90 / 100;
        } else if (customerType.equals("EMPLOYEE")) {
            total = total * 70 / 100;
        } else if (!customerType.equals("REGULAR")) {
            throw new IllegalArgumentException("tipo de cliente desconocido: " + customerType);
        }
        if (today().getDayOfWeek() == DayOfWeek.TUESDAY) {
            total = total * 95 / 100; // el error: también a EMPLOYEE
        }
        if (total < 50_000) {
            total += 9_900; // envío
        }
        // persistencia
        String id = String.format("ORD-%08d", nextId++);
        ORDERS.put(id, total);
        // notificación
        SENT_MAILS.add(email + ": tu pedido " + id + " por " + total + " centavos");
        // log
        log("pedido " + id + " de " + email + " = " + total);
        return id;
    }

    /** Seam: la fecha de hoy. Una subclase de prueba la fija. */
    protected LocalDate today() {
        return LocalDate.now();
    }

    /** Seam: el log. Una subclase de prueba lo calla o lo captura. */
    protected void log(String line) {
        System.out.println(line);
    }

    /** Lo que hacen las pruebas de caracterización entre caso y caso: el estado global obliga a limpiarlo. */
    static void reset() {
        ORDERS.clear();
        SENT_MAILS.clear();
        nextId = 1;
    }
}
