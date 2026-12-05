package se.yrgo.orderservice.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import se.yrgo.orderservice.controllers.requests.CreatePurchaseOrderRequest;
import se.yrgo.orderservice.domain.purchases.dto.PurchaseOrderDto;
import se.yrgo.orderservice.mapping.PurchaseOrderMapper;
import se.yrgo.orderservice.services.purchases.PurchaseOrderService;
import se.yrgo.orderservice.services.purchases.dto.CreatePurchaseOrderDto;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {
    private final PurchaseOrderService service;
    private final PurchaseOrderMapper mapper;

    public PurchaseOrderController(
            PurchaseOrderService service,
            PurchaseOrderMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PurchaseOrderDto> createPurchaseOrder(@RequestBody CreatePurchaseOrderRequest request) {
        CreatePurchaseOrderDto dto = mapper.toDto(request);

        PurchaseOrderDto response = service.createPurchaseOrder(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{purchaseOrderNumber}/arrive")
    public ResponseEntity<PurchaseOrderDto> markArrived(@PathVariable String purchaseOrderNumber) {
        PurchaseOrderDto response = service.markArrived(purchaseOrderNumber);

        return ResponseEntity.ok(response);
    }

}
