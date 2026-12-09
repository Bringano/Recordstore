package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderLineDto(
        Long productId,
        Long stockItemId,
        Long reservationId,
        LocalDateTime reservationExpiresAt,
        String productName,
        int quantity,
        BigDecimal price) {
}