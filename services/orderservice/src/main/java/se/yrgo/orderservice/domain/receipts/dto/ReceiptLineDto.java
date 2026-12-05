package se.yrgo.orderservice.domain.receipts.dto;

import java.math.BigDecimal;

public record ReceiptLineDto(
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {
}
