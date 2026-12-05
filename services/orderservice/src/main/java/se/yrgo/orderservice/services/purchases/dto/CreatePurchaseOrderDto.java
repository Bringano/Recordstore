package se.yrgo.orderservice.services.purchases.dto;

import java.util.List;

public record CreatePurchaseOrderDto(
        String supplier,
        List<CreatePurchaseOrderLineDto> lines) {
}
