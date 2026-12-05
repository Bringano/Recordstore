package se.yrgo.orderservice.mapping;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import se.yrgo.orderservice.domain.receipts.Receipt;
import se.yrgo.orderservice.domain.receipts.ReceiptLine;
import se.yrgo.orderservice.domain.receipts.dto.ReceiptDto;
import se.yrgo.orderservice.domain.receipts.dto.ReceiptLineDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReceiptMapper {

    @Mapping(target = "orderNumber", source = "order.orderNumber")
    ReceiptDto toDto(Receipt receipt);

    ReceiptLineDto toDto(ReceiptLine line);
}
