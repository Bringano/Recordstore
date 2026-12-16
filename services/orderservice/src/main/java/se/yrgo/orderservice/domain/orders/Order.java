package se.yrgo.orderservice.domain.orders;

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
 * A customer's order in the record store.
 * <p>
 * Created with status {@link OrderStatus#CREATED} when the customer goes to
 * the checkout, switches to {@link OrderStatus#CONFIRMED} when the customer
 * buys, and to {@link OrderStatus#COMPLETED} when the receipt is issued.
 * A {@code CREATED} order can also be {@link OrderStatus#CANCELLED}.
 * <p>
 * An order contains one or more {@link OrderLine}s.
 */
@Entity
@Table(name = "orders")
public class Order {
    /**
     * Fixed shipping cost in SEK, added to every order.
     */
    public static final BigDecimal SHIPPING_COST = new BigDecimal("49.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Public order number shown to the customer, unlike the internal {@link #id}.
     */
    @Column(nullable = false, unique = true, updatable = false)
    private String orderNumber = NumberGenerator.orderNumber();

    /** Id of the customer in userservice (no JPA relation, it lives in another service). */
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    /**
     * Shipping cost in SEK, set when the order is created and never changed.
     */
    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal shippingCost = SHIPPING_COST;

    /** When the order was created. */
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    /** Current status, see {@link OrderStatus} for the flow. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CREATED;

    /**
     * The products in the order, one line per stock item.
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_id", nullable = false)
    private List<OrderLine> lines = new ArrayList<>();

    /** Used by JPA only. */
    protected Order() {
    }

    /**
     * Creates an empty order with status {@link OrderStatus#CREATED}.
     *
     * @param userId id of the customer placing the order
     * @throws NullPointerException if {@code userId} is {@code null}
     */
    public Order(Long userId) {
        this.userId = Objects.requireNonNull(userId);
    }

    /**
     * Adds a new {@link OrderLine} into the existing order.
     * 
     * @param newOrderLine is the new {@link OrderLine} to be added in the order.
     * @throws IllegalStateException if the order is not
     *                               {@link OrderStatus#CREATED}.
     */
    public void addLine(OrderLine newOrderLine) {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Cannot modify a " + status + " order");
        }
        lines.add(newOrderLine);
    }

    /**
     * Changes the status of the order into {@link OrderStatus#CONFIRMED}
     * if an order is {@link OrderStatus#CREATED} and not empty.
     * 
     * @throws IllegalStateException if the order is not {@link OrderStatus#CREATED}
     *                               or has no lines.
     */
    public void confirm() {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Only a CREATED order can be confirmed");
        }
        if (lines.isEmpty()) {
            throw new IllegalStateException("Cannot confirm an empty order");
        }
        status = OrderStatus.CONFIRMED;
    }

    /**
     * Changes the status of the order into {@link OrderStatus#COMPLETED}
     * if the order is {@link OrderStatus#CONFIRMED}.
     * 
     * @throws IllegalStateException if the order is not
     *                               {@link OrderStatus#CONFIRMED}.
     */
    public void complete() {
        if (status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Only a CONFIRMED order can be completed");
        }
        status = OrderStatus.COMPLETED;
    }

    /**
     * Changes the status of the order into {@link OrderStatus#CANCELLED}
     * if the order is {@link OrderStatus#CREATED}.
     * 
     * @throws IllegalStateException if the order is not
     *                               {@link OrderStatus#CREATED}.
     */
    public void cancel() {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Only a CREATED order can be cancelled, this order is " + status);
        }
        status = OrderStatus.CANCELLED;
    }

    /**
     * Calculates and returns the subtotal cost of the order without the shipping
     * cost.
     * 
     * @return sum without the shipping cost.
     */
    public BigDecimal getSubtotal() {
        return lines.stream()
                .map(l -> l.getPrice().multiply(BigDecimal.valueOf(l.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculates the total cost of the order.
     *
     * @return subtotal plus shipping cost
     */
    public BigDecimal getTotal() {
        return getSubtotal().add(shippingCost);
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderLine> getLines() {
        return lines;
    }
}
