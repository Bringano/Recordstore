package se.yrgo.orderservice.controllers.requests;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

public record PurchaseOrderLineRequest(
        Long productId,
        int quantity,
        BigDecimal unitCost,
        Condition mediaCondition,
        Condition sleeveCondition) {
}
