package se.yrgo.orderservice.domain.purchases;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import se.yrgo.orderservice.util.NumberGenerator;

/**
 * An order of records from a supplier, used to fill up the stock.
 * <p>
 * Created as {@link PurchaseStatus#ORDERED}. When the delivery arrives it is
 * marked {@link PurchaseStatus#ARRIVED} and a stock received event is sent to
 * productservice. An order that has not arrived can be {@link PurchaseStatus#CANCELLED}.
 */
@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Public purchase order number, e.g. {@code PO-20261126-A1B2C3D4}. */
    @Column(nullable = false, unique = true)
    private String purchaseOrderNumber = NumberGenerator.purchaseOrderNumber();

    /** Name of the supplier the records are bought from. */
    @Column(nullable = false)
    private String supplier;

    /** When the purchase order was created. */
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    /** Current status, see {@link PurchaseStatus}. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseStatus status = PurchaseStatus.ORDERED;

    /** When the delivery arrived, {@code null} until then. */
    private Instant arrivedAt;

    /** The products in the purchase order. */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private List<PurchaseOrderLine> lines = new ArrayList<>();

    /** Used by JPA only. */
    protected PurchaseOrder() {
    }

    /**
     * Creates an empty purchase order with status {@link PurchaseStatus#ORDERED}.
     *
     * @param supplier name of the supplier
     * @throws NullPointerException if {@code supplier} is {@code null}
     */
    public PurchaseOrder(String supplier) {
        this.supplier = Objects.requireNonNull(supplier);
    }

    /**
     * Adds a line to the purchase order.
     *
     * @param line the line to add
     * @throws IllegalStateException if the purchase order is not {@link PurchaseStatus#ORDERED}
     */
    public void addLine(PurchaseOrderLine line) {
        if (status != PurchaseStatus.ORDERED) {
            throw new IllegalStateException("Cannot modify a " + status + " purchase order");
        }
        lines.add(line);
    }

    /**
     * Marks the delivery as arrived and records the time.
     *
     * @throws IllegalStateException if the purchase order is not {@link PurchaseStatus#ORDERED}
     */
    public void markArrived() {
        if (status != PurchaseStatus.ORDERED) {
            throw new IllegalStateException("Only an ORDERED purchase order can arrive");
        }
        status = PurchaseStatus.ARRIVED;
        arrivedAt = Instant.now();
    }

    /**
     * Cancels the purchase order.
     *
     * @throws IllegalStateException if the purchase order has already {@link PurchaseStatus#ARRIVED}
     */
    public void cancel() {
        if (status == PurchaseStatus.ARRIVED) {
            throw new IllegalStateException("Cannot cancel an arrived purchase");
        }
        status = PurchaseStatus.CANCELLED;
    }

    /**
     * Calculates what the purchase order costs.
     *
     * @return the sum of unit cost times quantity for all lines, in SEK
     */
    public BigDecimal getTotalCost() {
        return lines.stream()
                .map(l -> l.getUnitCost().multiply(BigDecimal.valueOf(l.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public String getPurchaseOrderNumber() {
        return purchaseOrderNumber;
    }

    public String getSupplier() {
        return supplier;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public Instant getArrivedAt() {
        return arrivedAt;
    }

    public List<PurchaseOrderLine> getLines() {
        return lines;
    }
}
