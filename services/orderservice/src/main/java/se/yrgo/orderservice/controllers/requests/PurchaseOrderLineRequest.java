package se.yrgo.orderservice.controllers.requests;

import java.math.BigDecimal;

import se.yrgo.orderservice.domain.purchases.Condition;

/**
 * One product in a {@link CreatePurchaseOrderRequest}.
 *
 * @param productId       id of the product in productservice
 * @param quantity        number of copies, must be greater than 0
 * @param unitCost        cost per copy in SEK
 * @param mediaCondition  grading of the record
 * @param sleeveCondition grading of the sleeve
 */
public record PurchaseOrderLineRequest(
        Long productId,
        int quantity,
        BigDecimal unitCost,
        Condition mediaCondition,
        Condition sleeveCondition) {
}
