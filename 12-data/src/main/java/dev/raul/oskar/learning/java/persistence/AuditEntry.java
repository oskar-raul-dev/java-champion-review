package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Una entrada de auditoría con id {@code IDENTITY} (autoincremental en la base). Para conocer el id, Hibernate tiene
 * que ejecutar el {@code INSERT} en el momento del {@code persist}, sin esperar al flush, y pierde el batch de
 * inserts. Es la diferencia con {@code SEQUENCE} que muestra {@code PersistenceTest.Hibernate}.
 */
@Entity
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    protected AuditEntry() {
    }

    public AuditEntry(String message) {
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }
}
