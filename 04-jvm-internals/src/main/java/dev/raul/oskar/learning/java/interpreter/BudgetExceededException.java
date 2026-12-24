package dev.raul.oskar.learning.java.interpreter;

/** El programa invitado gastó sus instrucciones. No la puede atrapar: la lanza el intérprete, no el programa. */
public final class BudgetExceededException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BudgetExceededException(long limit) {
        super("más de " + limit + " instrucciones");
    }
}
