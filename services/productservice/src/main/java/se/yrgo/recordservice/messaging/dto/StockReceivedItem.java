package se.yrgo.recordservice.messaging.dto;

import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.stockitem.ItemType;

import java.math.BigDecimal;

public record StockReceivedItem(
        Long musicProductId,
        Condition mediaCondition,
        Condition sleeveCondition,
        ItemType itemType,
        BigDecimal price,
        int quantity
) {
}
