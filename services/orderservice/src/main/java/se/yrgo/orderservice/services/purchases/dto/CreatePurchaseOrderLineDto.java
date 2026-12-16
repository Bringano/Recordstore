package se.yrgo.orderservice.services.purchases.dto;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

/**
 * One product in a {@link CreatePurchaseOrderDto}.
 *
 * @param productId       id of the product in productservice
 * @param quantity        number of copies, must be greater than 0
 * @param unitCost        cost per copy in SEK
 * @param mediaCondition  grading of the record
 * @param sleeveCondition grading of the sleeve
 */
public record CreatePurchaseOrderLineDto(
        Long productId,
        int quantity,
        BigDecimal unitCost,
        Condition mediaCondition,
        Condition sleeveCondition) {
}
