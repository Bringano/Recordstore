package se.yrgo.orderservice.domain.receipts.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
