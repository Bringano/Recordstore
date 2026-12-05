package se.yrgo.orderservice.controllers.requests;

import java.util.List;

public record CreatePurchaseOrderRequest(
        String supplier,
        List<PurchaseOrderLineRequest> lines) {
}
