package se.yrgo.orderservice.domain.purchases.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import se.yrgo.orderservice.domain.purchases.PurchaseStatus;

public record PurchaseOrderDto(
        String purchaseOrderNumber,
        String supplier,
        Instant createdAt,
        PurchaseStatus status,
        Instant arrivedAt,
        List<PurchaseOrderLineDto> lines,
        BigDecimal totalCost) {
}
