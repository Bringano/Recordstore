package se.yrgo.recordservice.messaging.dto;

import se.yrgo.recordservice.domain.music.stockitem.Condition;

import java.math.BigDecimal;

public record StockReceivedItem(
        Long musicProductId,
        Condition mediaCondition,
        Condition sleeveCondition,
        BigDecimal price,
        int quantity
) {
}
