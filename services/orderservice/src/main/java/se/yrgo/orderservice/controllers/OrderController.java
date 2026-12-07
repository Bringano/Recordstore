package se.yrgo.orderservice.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import se.yrgo.orderservice.controllers.requests.CreateOrderRequest;
import se.yrgo.orderservice.domain.orders.dto.OrderDto;
import se.yrgo.orderservice.mapping.OrderMapper;
import se.yrgo.orderservice.services.orders.OrderService;
import se.yrgo.orderservice.services.orders.dto.CreateOrderDto;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    private final OrderMapper mapper;

    public OrderController(OrderService service, OrderMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateOrderRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        CreateOrderDto dto = mapper.toDto(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOrder(dto));
    }

    @PostMapping("/{orderNumber}/confirm")
    public ResponseEntity<OrderDto> confirmOrder(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(service.confirm(orderNumber, Long.valueOf(jwt.getSubject()), isAdmin(auth)));
    }

    @PostMapping("/{orderNumber}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(service.cancel(orderNumber, Long.valueOf(jwt.getSubject()), isAdmin(auth)));
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        return ResponseEntity.ok(service.getAllOrders());
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderDto>> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(service.getOrdersByUser(userId));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<OrderDto> getByOrderNumber(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(service.getByOrderNumber(orderNumber, Long.valueOf(jwt.getSubject()), isAdmin(auth)));
    }

    static boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
