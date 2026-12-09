package se.yrgo.orderservice.domain.orders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long productId;

    @Column(nullable = false, updatable = false)
    private Long stockItemId;

    @Column(nullable = false, updatable = false)
    private Long reservationId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime reservationExpiresAt;

    @Column(nullable = false, updatable = false)
    private String productName;

    @Column(nullable = false, updatable = false)
    private int quantity;

    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal price;

    protected OrderLine() {
    }

    public OrderLine(
            Long productId,
            Long stockItemId,
            Long reservationId,
            LocalDateTime reservationExpiresAt,
            String productName,
            int quantity,
            BigDecimal price) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("price must be >= 0");
        }
        this.productId = Objects.requireNonNull(productId);
        this.stockItemId = Objects.requireNonNull(stockItemId);
        this.reservationId = Objects.requireNonNull(reservationId);
        this.reservationExpiresAt = Objects.requireNonNull(reservationExpiresAt);
        this.productName = Objects.requireNonNull(productName);
        this.quantity = quantity;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getStockItemId() {
        return stockItemId;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public LocalDateTime getReservationExpiresAt() {
        return reservationExpiresAt;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
