package se.yrgo.orderservice.domain.purchases.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import se.yrgo.orderservice.domain.purchases.PurchaseStatus;

/**
 * A purchase order as returned by the API.
 *
 * @param purchaseOrderNumber public purchase order number
 * @param supplier            name of the supplier
 * @param createdAt           when the purchase order was created (UTC)
 * @param status              current status, see {@link PurchaseStatus}
 * @param arrivedAt           when the delivery arrived (UTC), {@code null} until then
 * @param lines               the products in the purchase order
 * @param totalCost           what the purchase order costs in SEK
 */
public record PurchaseOrderDto(
        String purchaseOrderNumber,
        String supplier,
        Instant createdAt,
        PurchaseStatus status,
        Instant arrivedAt,
        List<PurchaseOrderLineDto> lines,
        BigDecimal totalCost) {
}
