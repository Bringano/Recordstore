package se.yrgo.orderservice.domain.orders;

/**
 * Status of an {@link Order}.
 * The flow: {@link #CREATED} -> {@link #CONFIRMED} -> {@link #COMPLETED}
 * Only a {@code CREATED} order can be {@link #CANCELLED}
 */
public enum OrderStatus {
    /**
     * The order is created and the products are automatically reserved. Lines can
     * be added in this state.
     */
    CREATED,
    /**
     * The order is locked. No lines can be added or removed.
     */
    CONFIRMED,
    /**
     * The purchase is done. The order is now shown to the customer.
     */
    COMPLETED,
    /**
     * The order was cancelled before it got confirmed.
     */
    CANCELLED
}
