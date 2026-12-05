package se.yrgo.orderservice.messaging.dto;

import java.util.List;

public record StockReceivedEvent(
        Long receiptId,
        List<StockReceivedItem> items) {

}
