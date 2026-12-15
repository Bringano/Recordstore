package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import se.yrgo.orderservice.domain.orders.OrderStatus;

public record OrderDto(
        Long id,
        String orderNumber,
        Long userId,
        BigDecimal shippingCost,
        Instant createdAt,
        OrderStatus status,
        List<OrderLineDto> lines,
        BigDecimal subtotal,
        BigDecimal total) {
}
