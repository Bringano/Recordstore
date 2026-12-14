package se.yrgo.orderservice.messaging.dto;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

public record StockReceivedItem(
        Long musicProductId,
        Condition mediaCondition,
        Condition sleeveCondition,
        String itemType,
        BigDecimal price,
        int quantity) {

}
