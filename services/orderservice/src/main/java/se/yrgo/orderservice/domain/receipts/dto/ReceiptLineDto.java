package se.yrgo.orderservice.domain.receipts.dto;

import java.math.BigDecimal;

/**
 * A receipt line used in {@link ReceiptDto}.
 *
 * @param productName display name of the product
 * @param quantity    number of copies
 * @param unitPrice   price per copy in SEK
 * @param lineTotal   unit price times quantity, in SEK
 */
public record ReceiptLineDto(
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {
}
