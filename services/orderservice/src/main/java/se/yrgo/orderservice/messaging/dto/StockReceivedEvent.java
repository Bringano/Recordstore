package se.yrgo.orderservice.messaging.dto;

import java.util.List;

public record StockReceivedEvent(
        Long purchaseOrderId,
        List<StockReceivedItem> items) {

}
