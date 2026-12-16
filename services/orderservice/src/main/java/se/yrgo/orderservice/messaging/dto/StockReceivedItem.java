package se.yrgo.orderservice.messaging.dto;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

/**
 * One product in a {@link StockReceivedEvent}.
 *
 * @param musicProductId  id of the product in productservice
 * @param mediaCondition  grading of the record
 * @param sleeveCondition grading of the sleeve
 * @param itemType        {@code "NEW"} or {@code "SECOND_HAND"}
 * @param price           cost per copy in SEK
 * @param quantity        number of copies
 */
public record StockReceivedItem(
        Long musicProductId,
        Condition mediaCondition,
        Condition sleeveCondition,
        String itemType,
        BigDecimal price,
        int quantity) {

}
