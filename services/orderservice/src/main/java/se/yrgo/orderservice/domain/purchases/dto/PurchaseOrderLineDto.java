package se.yrgo.orderservice.domain.purchases.dto;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

/**
 * A purchase order line used in {@link PurchaseOrderDto}.
 *
 * @param productId       id of the product in productservice
 * @param quantity        number of copies
 * @param unitCost        cost per copy in SEK
 * @param mediaCondition  grading of the record
 * @param sleeveCondition grading of the sleeve
 */
public record PurchaseOrderLineDto(
        Long productId,
        int quantity,
        BigDecimal unitCost,
        Condition mediaCondition,
        Condition sleeveCondition) {
}
