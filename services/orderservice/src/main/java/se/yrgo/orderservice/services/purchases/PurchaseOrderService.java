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

/**
 * Handles purchase orders from suppliers.
 * <p>
 * When a purchase order arrives, a {@link StockReceivedEvent} is saved in the
 * outbox in the same transaction and later sent to productservice by the
 * {@link se.yrgo.orderservice.messaging.OutboxRelay}.
 */
@Service
public class PurchaseOrderService {
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;
    private final PurchaseOrderMapper mapper;

    /**
     * Creates the service.
     *
     * @param purchaseOrderRepository where purchase orders are stored
     * @param outboxRepository        where outgoing events are stored
     * @param jsonMapper              turns events into JSON
     * @param mapper                  maps purchase orders to DTOs
     */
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

    /**
     * Creates a purchase order with status {@link se.yrgo.orderservice.domain.purchases.PurchaseStatus#ORDERED}.
     *
     * @param dto the supplier and the products to order
     * @return the created purchase order
     * @throws IllegalArgumentException if a line has quantity 0 or less, or a negative cost
     */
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

    /**
     * Marks a purchase order as arrived and saves a stock received event in the outbox.
     *
     * @param purchaseOrderNumber the purchase order that has arrived
     * @return the updated purchase order
     * @throws PurchaseOrderNotFoundException if the purchase order does not exist
     * @throws IllegalStateException          if the purchase order is not ordered
     */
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

    /**
     * Finds a purchase order by its number.
     *
     * @param purchaseOrderNumber the purchase order number
     * @return the purchase order
     * @throws PurchaseOrderNotFoundException if the purchase order does not exist
     */
    private PurchaseOrder findPurchaseOrder(String purchaseOrderNumber) {
        return purchaseOrderRepository.findByPurchaseOrderNumber(purchaseOrderNumber)
                .orElseThrow(() -> new PurchaseOrderNotFoundException(
                        "Purchase order " + purchaseOrderNumber + " not found"));
    }

    /**
     * Turns a purchase order line into an item in the stock received event.
     * Records in {@link Condition#NEW} condition become {@code "NEW"}, the rest {@code "SECOND_HAND"}.
     *
     * @param line the purchase order line
     * @return the event item
     */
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
