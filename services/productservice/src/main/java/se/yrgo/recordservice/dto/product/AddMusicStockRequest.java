package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.stockitem.ItemType;

import java.math.BigDecimal;

public record AddMusicStockRequest(
        ItemType itemType,
        int quantity,
        Condition mediaCondition,
        Condition sleeveCondition,
        BigDecimal price
) {
}
