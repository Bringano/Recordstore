package se.yrgo.orderservice.client;

import java.math.BigDecimal;

public record StockInfo(
        Long stockItemId,
        String mediaCondition,
        String sleeveCondition,
        BigDecimal effectivePrice,
        int availableQuantity) {
}
