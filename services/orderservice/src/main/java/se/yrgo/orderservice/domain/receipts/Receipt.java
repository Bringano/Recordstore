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

@Entity
@Table(name = "receipts")
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String receiptNumber = NumberGenerator.receiptNumber();

    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", unique = true, updatable = false)
    private Order order;

    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal shippingCost;

    @Column(nullable = false, updatable = false)
    private Instant issuedAt = Instant.now();

    @Column(updatable = false)
    private Long userId;

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal total;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "receipt_id")
    private List<ReceiptLine> lines = new ArrayList<>();

    protected Receipt() {
    }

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
