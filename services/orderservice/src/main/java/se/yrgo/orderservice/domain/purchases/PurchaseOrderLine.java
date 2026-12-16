package se.yrgo.orderservice.domain.purchases;

import java.math.BigDecimal;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** A line in a {@link PurchaseOrder}: one product, how many copies and what they cost. */
@Entity
public class PurchaseOrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id of the product in productservice. */
    @Column(nullable = false)
    private Long productId;

    /** Number of copies, always greater than 0. */
    @Column(nullable = false)
    private int quantity;

    /** What the store pays the supplier per copy, in SEK. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    /** Grading of the record itself. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Condition mediaCondition;

    /** Grading of the sleeve. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Condition sleeveCondition;

    /** Used by JPA only. */
    protected PurchaseOrderLine() {
    }

    /**
     * Creates a purchase order line.
     *
     * @param productId       id of the product in productservice
     * @param quantity        number of copies, must be greater than 0
     * @param unitCost        cost per copy in SEK, must not be negative
     * @param mediaCondition  grading of the record
     * @param sleeveCondition grading of the sleeve
     * @throws IllegalArgumentException if quantity is 0 or less, or unitCost is negative
     * @throws NullPointerException     if any argument is {@code null}
     */
    public PurchaseOrderLine(
            Long productId,
            int quantity,
            BigDecimal unitCost,
            Condition mediaCondition,
            Condition sleeveCondition) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (unitCost.signum() < 0) {
            throw new IllegalArgumentException("unitCost must be >= 0");
        }
        this.productId = Objects.requireNonNull(productId);
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.mediaCondition = Objects.requireNonNull(mediaCondition);
        this.sleeveCondition = Objects.requireNonNull(sleeveCondition);
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public Condition getMediaCondition() {
        return mediaCondition;
    }

    public Condition getSleeveCondition() {
        return sleeveCondition;
    }

}
