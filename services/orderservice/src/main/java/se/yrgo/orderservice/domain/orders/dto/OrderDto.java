package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import se.yrgo.orderservice.domain.orders.OrderStatus;

/**
 * An order that is returned by the API, e.g. for the receipt.
 * 
 * @param id           database id
 * @param orderNumber  public order number that is shown to the customer
 * @param userId       the id of the customer in userservice
 * @param shippingCost shipping cost in SEK
 * @param createdAt    when the order was created in UTC
 * @param status       current status, see {@link OrderStatus}
 * @param lines        the products in the order
 * @param subtotal     the total cost of all lines in SEK, without shipping
 * @param total        the subtotal plus shipping in SEK
 */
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
