package se.yrgo.recordservice.messaging;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import se.yrgo.recordservice.messaging.dto.StockReceivedEvent;
import se.yrgo.recordservice.service.StockService;
import tools.jackson.databind.json.JsonMapper;

@Component
public class StockReceivedListener {
    private final StockService stockService;
    private final JsonMapper jsonMapper;

    public StockReceivedListener(StockService stockService, JsonMapper jsonMapper) {
        this.stockService = stockService;
        this.jsonMapper = jsonMapper;
    }

    @JmsListener(destination = "stock.received")
    public void receivedStock(String message) {

        StockReceivedEvent event = jsonMapper.readValue(message, StockReceivedEvent.class);

        stockService.receiveStock(event);
    }
}
