package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;

public record OrderLineDto(
                Long productId,
                Long stockItemId,
                Long reservationId,
                String productName,
                int quantity,
                BigDecimal price) {
}