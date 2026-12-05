package se.yrgo.orderservice.services.purchases;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.domain.outbox.Outbox;
import se.yrgo.orderservice.domain.purchases.PurchaseOrder;
import se.yrgo.orderservice.domain.purchases.PurchaseOrderLine;
import se.yrgo.orderservice.messaging.dto.StockReceivedEvent;
import se.yrgo.orderservice.messaging.dto.StockReceivedItem;
import se.yrgo.orderservice.repository.OutboxRepository;
import se.yrgo.orderservice.repository.PurchaseOrderRepository;
import se.yrgo.orderservice.services.purchases.exceptions.PurchaseOrderNotFoundException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class PurchaseOrderService {
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            OutboxRepository outboxRepository,
            JsonMapper jsonMapper) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.outboxRepository = outboxRepository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public PurchaseOrder markArrived(String purchaseOrderNumber) {
        PurchaseOrder purchaseOrder = getByPurchaseOrderNumber(purchaseOrderNumber);
        purchaseOrder.markArrived();

        List<StockReceivedItem> items = purchaseOrder.getLines().stream()
                .map(this::toItem)
                .toList();

        StockReceivedEvent event = new StockReceivedEvent(purchaseOrder.getId(), items);

        String jsonEvent = jsonMapper.writeValueAsString(event);

        Outbox outbox = new Outbox("StockReceived", purchaseOrderNumber, jsonEvent);

        outboxRepository.save(outbox);

        return purchaseOrder;
    }

    public PurchaseOrder getByPurchaseOrderNumber(String purchaseOrderNumber) {
        return purchaseOrderRepository.findByPurchaseOrderNumber(purchaseOrderNumber)
                .orElseThrow(() -> new PurchaseOrderNotFoundException(
                        "PurchaseOrder " + purchaseOrderNumber + " not found"));
    }

    private StockReceivedItem toItem(PurchaseOrderLine line) {
        return new StockReceivedItem(
                line.getProductId(),
                line.getMediaCondition(),
                line.getSleeveCondition(),
                line.getUnitCost(),
                line.getQuantity());
    }
}
