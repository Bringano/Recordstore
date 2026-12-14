package se.yrgo.orderservice.services.purchases;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.domain.outbox.Outbox;
import se.yrgo.orderservice.domain.purchases.Condition;
import se.yrgo.orderservice.domain.purchases.PurchaseOrder;
import se.yrgo.orderservice.domain.purchases.PurchaseOrderLine;
import se.yrgo.orderservice.domain.purchases.dto.PurchaseOrderDto;
import se.yrgo.orderservice.mapping.PurchaseOrderMapper;
import se.yrgo.orderservice.messaging.dto.StockReceivedEvent;
import se.yrgo.orderservice.messaging.dto.StockReceivedItem;
import se.yrgo.orderservice.repository.OutboxRepository;
import se.yrgo.orderservice.repository.PurchaseOrderRepository;
import se.yrgo.orderservice.services.purchases.dto.CreatePurchaseOrderDto;
import se.yrgo.orderservice.services.purchases.dto.CreatePurchaseOrderLineDto;
import se.yrgo.orderservice.services.purchases.exceptions.PurchaseOrderNotFoundException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class PurchaseOrderService {
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;
    private final PurchaseOrderMapper mapper;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            OutboxRepository outboxRepository,
            JsonMapper jsonMapper,
            PurchaseOrderMapper mapper) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.outboxRepository = outboxRepository;
        this.jsonMapper = jsonMapper;
        this.mapper = mapper;
    }

    @Transactional
    public PurchaseOrderDto createPurchaseOrder(CreatePurchaseOrderDto dto) {
        PurchaseOrder purchaseOrder = new PurchaseOrder(dto.supplier());

        for (CreatePurchaseOrderLineDto line : dto.lines()) {
            purchaseOrder.addLine(new PurchaseOrderLine(
                    line.productId(),
                    line.quantity(),
                    line.unitCost(),
                    line.mediaCondition(),
                    line.sleeveCondition()));
        }

        return mapper.toDto(purchaseOrderRepository.save(purchaseOrder));
    }

    @Transactional
    public PurchaseOrderDto markArrived(String purchaseOrderNumber) {
        PurchaseOrder purchaseOrder = findPurchaseOrder(purchaseOrderNumber);
        purchaseOrder.markArrived();

        List<StockReceivedItem> items = purchaseOrder.getLines().stream()
                .map(this::toItem)
                .toList();
        StockReceivedEvent event = new StockReceivedEvent(purchaseOrder.getId(), items);
        String jsonEvent = jsonMapper.writeValueAsString(event);
        outboxRepository.save(new Outbox("StockReceived", purchaseOrderNumber, jsonEvent));

        return mapper.toDto(purchaseOrder);
    }

    private PurchaseOrder findPurchaseOrder(String purchaseOrderNumber) {
        return purchaseOrderRepository.findByPurchaseOrderNumber(purchaseOrderNumber)
                .orElseThrow(() -> new PurchaseOrderNotFoundException(
                        "Purchase order " + purchaseOrderNumber + " not found"));
    }

    private StockReceivedItem toItem(PurchaseOrderLine line) {
        return new StockReceivedItem(
                line.getProductId(),
                line.getMediaCondition(),
                line.getSleeveCondition(),
                line.getMediaCondition() == Condition.NEW ? "NEW" : "SECOND_HAND",
                line.getUnitCost(),
                line.getQuantity());
    }
}
