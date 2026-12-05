package se.yrgo.orderservice.domain.purchases.dto;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

public record PurchaseOrderLineDto(
        Long productId,
        int quantity,
        BigDecimal unitCost,
        Condition mediaCondition,
        Condition sleeveCondition) {
}
