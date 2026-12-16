package se.yrgo.orderservice.services.orders.dto;

import java.util.List;

/**
 * Input to {@link se.yrgo.orderservice.services.orders.OrderService#createOrder(CreateOrderDto)}.
 *
 * @param userId id of the customer placing the order
 * @param lines  the products to order
 */
public record CreateOrderDto(
        Long userId,
        List<CreateOrderLineDto> lines) {
}
