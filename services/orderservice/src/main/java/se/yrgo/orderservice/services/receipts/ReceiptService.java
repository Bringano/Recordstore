package se.yrgo.orderservice.services.receipts;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderLine;
import se.yrgo.orderservice.domain.receipts.Receipt;
import se.yrgo.orderservice.domain.receipts.ReceiptLine;
import se.yrgo.orderservice.domain.receipts.dto.ReceiptDto;
import se.yrgo.orderservice.mapping.ReceiptMapper;
import se.yrgo.orderservice.repository.OrderRepository;
import se.yrgo.orderservice.repository.ReceiptRepository;
import se.yrgo.orderservice.services.orders.exceptions.OrderNotFoundException;
import se.yrgo.orderservice.services.receipts.exceptions.ReceiptNotFoundException;

@Service
public class ReceiptService {
    private final ReceiptRepository receiptRepository;
    private final OrderRepository orderRepository;
    private final ReceiptMapper mapper;

    public ReceiptService(
            ReceiptRepository receiptRepository,
            OrderRepository orderRepository,
            ReceiptMapper mapper) {
        this.receiptRepository = receiptRepository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ReceiptDto createReceipt(String orderNumber, Long userId, boolean admin) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .filter(o -> admin || o.getUserId().equals(userId))
                .orElseThrow(() -> new OrderNotFoundException("Order " + orderNumber + " not found"));

        if (receiptRepository.findByOrderNumber(orderNumber).isPresent()) {
            throw new IllegalStateException("Receipt already exists for order " + orderNumber);
        }

        Receipt receipt = new Receipt(
                order,
                order.getUserId(),
                order.getTotal());

        for (OrderLine line : order.getLines()) {
            receipt.addLine(new ReceiptLine(
                    line.getProductName(),
                    line.getQuantity(),
                    line.getPrice()));
        }

        receiptRepository.save(receipt);

        order.complete();

        return mapper.toDto(receipt);
    }

    @Transactional(readOnly = true)
    public ReceiptDto getReceiptByOrderNumber(String orderNumber, Long userId, boolean admin) {
        return receiptRepository.findByOrderNumber(orderNumber)
                .filter(r -> admin || r.getUserId().equals(userId))
                .map(mapper::toDto)
                .orElseThrow(() -> new ReceiptNotFoundException("No receipt for order " + orderNumber));
    }

    @Transactional(readOnly = true)
    public List<ReceiptDto> getReceiptsByUser(Long userId) {
        return receiptRepository.findByUserId(userId).stream()
                .map(mapper::toDto)
                .toList();
    }
}
