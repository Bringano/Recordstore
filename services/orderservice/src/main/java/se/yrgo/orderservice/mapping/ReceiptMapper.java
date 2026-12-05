package se.yrgo.orderservice.mapping;

import org.springframework.stereotype.Component;

import se.yrgo.orderservice.domain.receipts.Receipt;
import se.yrgo.orderservice.domain.receipts.ReceiptLine;
import se.yrgo.orderservice.domain.receipts.dto.ReceiptDto;
import se.yrgo.orderservice.domain.receipts.dto.ReceiptLineDto;

@Component
public class ReceiptMapper {

    public ReceiptDto toDto(Receipt receipt) {
        return new ReceiptDto(
                receipt.getId(),
                receipt.getReceiptNumber(),
                receipt.getOrder().getOrderNumber(),
                receipt.getIssuedAt(),
                receipt.getUserId(),
                receipt.getTotal(),
                receipt.getLines().stream()
                        .map(this::toDto)
                        .toList());
    }

    private ReceiptLineDto toDto(ReceiptLine line) {
        return new ReceiptLineDto(
                line.getProductName(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getLineTotal());
    }
}
