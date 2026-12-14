package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.stockitem.Condition;

import java.math.BigDecimal;

public record MusicStockResponse(
        Long stockItemId,
        Condition mediaCondition,
        Condition sleeveCondition,
        BigDecimal price,
        BigDecimal effectivePrice,
        Long campaignId,
        int quantity,
        int reservedQuantity,
        int availableQuantity
) {
}
