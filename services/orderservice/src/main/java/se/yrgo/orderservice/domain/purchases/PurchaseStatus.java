package se.yrgo.orderservice.domain.purchases;

/**
 * Status of a {@link PurchaseOrder}.
 * <p>
 * The flow: {@link #ORDERED} -&gt; {@link #ARRIVED}.
 * An order that has not arrived can be {@link #CANCELLED}.
 */
public enum PurchaseStatus {
    /** Ordered from the supplier but not delivered yet. Lines can be added. */
    ORDERED,
    /** The delivery has arrived and productservice has been told to add the stock. */
    ARRIVED,
    /** The purchase order was cancelled before it arrived. */
    CANCELLED
}
