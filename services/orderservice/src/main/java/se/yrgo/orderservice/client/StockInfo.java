package se.yrgo.orderservice.client;

import java.math.BigDecimal;

/**
 * A stock item for a product as returned by productservice, e.g. a new or a second-hand copy.
 *
 * @param stockItemId       id of the stock item
 * @param mediaCondition    grading of the record
 * @param sleeveCondition   grading of the sleeve
 * @param effectivePrice    price per copy in SEK, the sale price if there is one
 * @param availableQuantity number of copies that can be reserved
 */
public record StockInfo(
        Long stockItemId,
        String mediaCondition,
        String sleeveCondition,
        BigDecimal effectivePrice,
        int availableQuantity) {
}
