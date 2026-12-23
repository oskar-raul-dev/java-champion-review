package dev.raul.oskar.learning.java.exceptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Recorrido corto de la lección {@code exceptions}. Los casos completos están en {@code ExceptionsTest}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("== try-with-resources ==");
        List<String> log = new ArrayList<>();
        try {
            Resources.twoResources(log, true, true);
        } catch (IllegalStateException e) {
            System.out.println("principal: " + e.getMessage());
            for (Throwable s : e.getSuppressed()) {
                System.out.println("  suprimida: " + s.getMessage());
            }
        }
        System.out.println("bitácora: " + log);

        System.out.println("== finally ==");
        System.out.println("return en finally: " + FinallyTraps.returnInFinallySwallows());

        System.out.println("== Traducción entre capas ==");
        var service = new ShopErrors.InventoryService(ShopErrors.repository(Map.of(), true));
        try {
            service.reserve("ELE-0042", 1);
        } catch (ShopErrors.ShopException e) {
            System.out.println(e.code() + ": " + e.getMessage() + " (causa: " + ShopErrors.rootCause(e) + ")");
        }

        System.out.println("== Helpful NPE ==");
        try {
            HelpfulNpe.emailLength(new HelpfulNpe.Order(new HelpfulNpe.Customer(null)));
        } catch (NullPointerException e) {
            System.out.println(e.getMessage());
        }
    }
}
