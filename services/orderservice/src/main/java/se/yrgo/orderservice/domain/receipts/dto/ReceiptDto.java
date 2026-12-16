package se.yrgo.orderservice.domain.receipts.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * A receipt as returned by the API.
 *
 * @param id            internal database id
 * @param receiptNumber public receipt number
 * @param orderNumber   number of the order the receipt belongs to
 * @param issuedAt      when the receipt was issued (UTC)
 * @param userId        id of the customer in userservice
 * @param lines         the products on the receipt
 * @param shippingCost  shipping cost in SEK
 * @param total         total cost in SEK including shipping
 */
public record ReceiptDto(
        Long id,
        String receiptNumber,
        String orderNumber,
        Instant issuedAt,
        Long userId,
        List<ReceiptLineDto> lines,
        BigDecimal shippingCost,
        BigDecimal total) {
}
