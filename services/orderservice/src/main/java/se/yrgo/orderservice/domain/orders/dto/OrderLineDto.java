package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;

public record OrderLineDto(
        Long productId,
        String productName,
        int quantity,
        BigDecimal price) {
}
