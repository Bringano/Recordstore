package se.yrgo.orderservice.controllers.requests;

/**
 * One product in a {@link CreateOrderRequest}.
 *
 * @param productId   id of the product in productservice
 * @param stockItemId id of the stock item to buy, e.g. a specific second-hand copy
 * @param quantity    number of copies, must be greater than 0
 */
public record OrderLineRequest(
                Long productId,
                Long stockItemId,
                int quantity) {
}
