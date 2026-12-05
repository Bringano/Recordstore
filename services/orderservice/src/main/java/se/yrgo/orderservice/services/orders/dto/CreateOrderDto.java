package se.yrgo.orderservice.services.orders.dto;

import java.util.List;

public record CreateOrderDto(
        Long userId,
        List<CreateOrderLineDto> lines) {
}
