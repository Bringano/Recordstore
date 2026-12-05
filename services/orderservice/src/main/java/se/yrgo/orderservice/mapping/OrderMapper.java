package se.yrgo.orderservice.mapping;

import org.springframework.stereotype.Component;

import se.yrgo.orderservice.controllers.requests.CreateOrderRequest;
import se.yrgo.orderservice.controllers.requests.OrderLineRequest;
import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderLine;
import se.yrgo.orderservice.domain.orders.dto.OrderDto;
import se.yrgo.orderservice.domain.orders.dto.OrderLineDto;
import se.yrgo.orderservice.services.orders.dto.CreateOrderDto;
import se.yrgo.orderservice.services.orders.dto.CreateOrderLineDto;

@Component
public class OrderMapper {

    public CreateOrderDto toDto(CreateOrderRequest request, Long userId) {
        if (request == null || request.lines() == null || request.lines().isEmpty()) {
            throw new IllegalArgumentException("An order must have at least one line");
        }
        return new CreateOrderDto(
                userId,
                request.lines().stream()
                        .map(this::toDto)
                        .toList());
    }

    public OrderDto toDto(Order order) {
        return new OrderDto(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getLines().stream()
                        .map(this::toDto)
                        .toList(),
                order.getTotal());
    }

    private CreateOrderLineDto toDto(OrderLineRequest line) {
        return new CreateOrderLineDto(line.productId(), line.quantity());
    }

    private OrderLineDto toDto(OrderLine line) {
        return new OrderLineDto(
                line.getProductId(),
                line.getProductName(),
                line.getQuantity(),
                line.getPrice());
    }
}
