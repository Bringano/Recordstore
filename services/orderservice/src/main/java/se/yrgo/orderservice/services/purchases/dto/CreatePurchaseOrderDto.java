package se.yrgo.orderservice.services.purchases.dto;

import java.util.List;

/**
 * Input to {@link se.yrgo.orderservice.services.purchases.PurchaseOrderService#createPurchaseOrder(CreatePurchaseOrderDto)}.
 *
 * @param supplier name of the supplier
 * @param lines    the products to order
 */
public record CreatePurchaseOrderDto(
        String supplier,
        List<CreatePurchaseOrderLineDto> lines) {
}
