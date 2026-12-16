package se.yrgo.orderservice.services.orders.dto;

/**
 * One product in a {@link CreateOrderDto}.
 *
 * @param productId   id of the product in productservice
 * @param stockItemId id of the stock item to buy
 * @param quantity    number of copies, must be greater than 0
 */
public record CreateOrderLineDto(
                Long productId,
                Long stockItemId,
                int quantity) {
}
