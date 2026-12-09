package se.yrgo.orderservice.services.orders.dto;

public record CreateOrderLineDto(
                Long productId,
                Long stockItemId,
                int quantity) {
}
