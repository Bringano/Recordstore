package se.yrgo.orderservice.controllers.requests;

import java.util.List;

/**
 * Request body for creating a purchase order.
 *
 * @param supplier name of the supplier
 * @param lines    the products to order, must not be empty
 */
public record CreatePurchaseOrderRequest(
        String supplier,
        List<PurchaseOrderLineRequest> lines) {
}
