package se.yrgo.orderservice.domain.orders;

/**
 * Status of an {@link Order}.
 * <p>
 * The flow: {@link #CREATED} -&gt; {@link #CONFIRMED} -&gt; {@link #COMPLETED}.
 * Only a {@code CREATED} order can be {@link #CANCELLED}.
 */
public enum OrderStatus {
    /**
     * The order is created and the products are automatically reserved. Lines can
     * be added in this state.
     */
    CREATED,
    /**
     * The customer has bought the order and the reservations are completed in
     * productservice. No lines can be added or removed. Shown to the customer.
     */
    CONFIRMED,
    /**
     * The receipt has been issued. Shown to the customer.
     */
    COMPLETED,
    /**
     * The order was cancelled before it got confirmed.
     */
    CANCELLED
}
