package se.yrgo.orderservice.services.purchases.dto;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

public record CreatePurchaseOrderLineDto(
        Long productId,
        int quantity,
        BigDecimal unitCost,
        Condition mediaCondition,
        Condition sleeveCondition) {
}
