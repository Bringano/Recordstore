package se.yrgo.orderservice.controllers.requests;

import java.util.List;

/**
 * Request body for creating an order. The customer is taken from the JWT.
 *
 * @param lines the products to order, must not be empty
 */
public record CreateOrderRequest(
        List<OrderLineRequest> lines) {
}
