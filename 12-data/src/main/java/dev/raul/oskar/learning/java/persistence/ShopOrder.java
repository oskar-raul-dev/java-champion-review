package dev.raul.oskar.learning.java.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Un pedido como entidad JPA. Lo que importa para la lección:
 *
 * <ul>
 *   <li>Id con {@code SEQUENCE} y {@code allocationSize = 50}: Hibernate pide 50 ids de una vez y puede diferir los
 *       {@code INSERT} hasta el flush (con {@code IDENTITY} no puede: ver {@link AuditEntry}).</li>
 *   <li>{@code @OneToMany} es LAZY por defecto: las líneas se cargan al tocarlas, y en un bucle eso es N+1.</li>
 *   <li>{@code equals}/{@code hashCode} por id, con {@code hashCode} constante: el id es {@code null} hasta el
 *       persist, y un hash que cambia saca al objeto de su lugar en un {@code HashSet}. Nada de {@code @Data} de
 *       Lombok: generaría ambos con todos los campos, incluida la colección LAZY.</li>
 * </ul>
 */
@Entity
@Table(name = "shop_order")
public class ShopOrder {

    public enum Status { PLACED, PAID, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "order_seq")
    @SequenceGenerator(name = "order_seq", sequenceName = "order_seq", allocationSize = 50)
    private Long id;

    @Column(nullable = false)
    private String customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    /** Para JPA: las entidades necesitan un constructor sin argumentos (puede ser protegido). */
    protected ShopOrder() {
    }

    public ShopOrder(String customer) {
        this.customer = customer;
        this.status = Status.PLACED;
    }

    public ShopOrder addLine(String sku, int quantity, BigDecimal unitPrice) {
        lines.add(new OrderLine(this, sku, quantity, unitPrice)); // los dos lados de la relación, siempre juntos
        return this;
    }

    /** Toca la colección: si el pedido vino de una consulta sin {@code join fetch}, esto dispara un SELECT. */
    public BigDecimal total() {
        return lines.stream().map(OrderLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        // getClass() y no instanceof: Hibernate puede devolver un proxy (una subclase) en lugar de la entidad
        if (o == null || org.hibernate.Hibernate.getClass(this) != org.hibernate.Hibernate.getClass(o)) {
            return false;
        }
        return id != null && id.equals(((ShopOrder) o).getId());
    }

    @Override
    public int hashCode() {
        return ShopOrder.class.hashCode(); // constante: no cambia cuando el persist asigna el id
    }

    @Override
    public String toString() {
        return "ShopOrder[id=" + id + ", customer=" + customer + ", status=" + status + "]"; // sin las líneas
    }
}
