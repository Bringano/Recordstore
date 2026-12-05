package se.yrgo.orderservice.mapping;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import se.yrgo.orderservice.controllers.requests.CreatePurchaseOrderRequest;
import se.yrgo.orderservice.controllers.requests.PurchaseOrderLineRequest;
import se.yrgo.orderservice.domain.purchases.PurchaseOrder;
import se.yrgo.orderservice.domain.purchases.PurchaseOrderLine;
import se.yrgo.orderservice.domain.purchases.dto.PurchaseOrderDto;
import se.yrgo.orderservice.domain.purchases.dto.PurchaseOrderLineDto;
import se.yrgo.orderservice.services.purchases.dto.CreatePurchaseOrderDto;
import se.yrgo.orderservice.services.purchases.dto.CreatePurchaseOrderLineDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PurchaseOrderMapper {

    default CreatePurchaseOrderDto toDto(CreatePurchaseOrderRequest request) {
        if (request == null || request.lines() == null || request.lines().isEmpty()) {
            throw new IllegalArgumentException("A purchase order must have at least one line");
        }
        return toCreatePurchaseOrderDto(request);
    }

    CreatePurchaseOrderDto toCreatePurchaseOrderDto(CreatePurchaseOrderRequest request);

    CreatePurchaseOrderLineDto toDto(PurchaseOrderLineRequest line);

    PurchaseOrderDto toDto(PurchaseOrder purchaseOrder);

    PurchaseOrderLineDto toDto(PurchaseOrderLine line);
}
