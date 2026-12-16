package se.yrgo.orderservice.domain.receipts;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A line on a {@link Receipt}: one product, how many copies and what they cost. */
@Entity
@Table(name = "receipt_lines")
public class ReceiptLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Display name of the product at the time of purchase. */
    private String productName;
    /** Number of copies. */
    private int quantity;

    /** Price per copy in SEK. */
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /** Unit price times quantity, in SEK. */
    @Column(precision = 12, scale = 2)
    private BigDecimal lineTotal;

    /** Used by JPA only. */
    protected ReceiptLine() {
    }

    /**
     * Creates a receipt line and calculates the line total.
     *
     * @param productName display name of the product
     * @param quantity    number of copies, must be greater than 0
     * @param unitPrice   price per copy in SEK
     * @throws IllegalArgumentException if quantity is 0 or less
     */
    public ReceiptLine(
            String productName,
            int quantity,
            BigDecimal unitPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
