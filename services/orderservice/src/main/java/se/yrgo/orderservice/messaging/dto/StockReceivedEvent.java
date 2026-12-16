package se.yrgo.orderservice.messaging.dto;

import java.util.List;

/**
 * Event sent to productservice when a purchase order has arrived, so the stock can be added.
 *
 * @param purchaseOrderId id of the purchase order
 * @param items           the products that arrived
 */
public record StockReceivedEvent(
        Long purchaseOrderId,
        List<StockReceivedItem> items) {

}
