package se.yrgo.orderservice.domain.receipts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderStatus;
import se.yrgo.orderservice.util.NumberGenerator;

/**
 * A receipt for a bought {@link Order}.
 * <p>
 * Created when the order is {@link OrderStatus#CONFIRMED}. Names, prices and
 * totals are copied into the receipt so it never changes afterwards.
 * There is at most one receipt per order.
 */
@Entity
@Table(name = "receipts")
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Public receipt number, e.g. {@code RCP-20261126-A1B2C3D4}. */
    @Column(nullable = false, unique = true, updatable = false)
    private String receiptNumber = NumberGenerator.receiptNumber();

    /** The order the receipt belongs to. */
    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", unique = true, updatable = false)
    private Order order;

    /** Shipping cost in SEK, copied from the order. */
    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal shippingCost;

    /** When the receipt was issued. */
    @Column(nullable = false, updatable = false)
    private Instant issuedAt = Instant.now();

    /** Id of the customer in userservice. */
    @Column(updatable = false)
    private Long userId;

    /** Total cost in SEK including shipping. */
    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal total;

    /** The products on the receipt. */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "receipt_id")
    private List<ReceiptLine> lines = new ArrayList<>();

    /** Used by JPA only. */
    protected Receipt() {
    }

    /**
     * Creates a receipt for a confirmed order. The shipping cost is copied from the order.
     *
     * @param order  the order to create a receipt for
     * @param userId id of the customer
     * @param total  total cost in SEK including shipping
     * @throws IllegalStateException if the order is not {@link OrderStatus#CONFIRMED}
     */
    public Receipt(
            Order order,
            Long userId,
            BigDecimal total) {
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("The order must be confirmed to create a receipt");
        }
        this.order = order;
        this.userId = userId;
        this.total = total;
        this.shippingCost = order.getShippingCost();
    }

    /**
     * Adds a line to the receipt.
     *
     * @param newReceiptLine the line to add
     */
    public void addLine(ReceiptLine newReceiptLine) {
        lines.add(newReceiptLine);
    }

    public Long getId() {
        return id;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public Order getOrder() {
        return order;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<ReceiptLine> getLines() {
        return lines;
    }
}
