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

/**
 * REST endpoints for customer orders under {@code /api/orders}.
 * <p>
 * The customer id is read from the JWT subject. Customers can only see and
 * change their own orders, admins can handle all orders.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    private final OrderMapper mapper;

    /**
     * Creates the controller.
     *
     * @param service the order service
     * @param mapper  maps requests to DTOs
     */
    public OrderController(OrderService service, OrderMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    /**
     * Creates an order and reserves the products. Called when the customer goes to the checkout.
     *
     * @param jwt     the logged in customer
     * @param request the products to order
     * @return 201 with the created order
     */
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateOrderRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        CreateOrderDto dto = mapper.toDto(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOrder(dto));
    }

    /**
     * Buys the order. Called when the customer clicks buy.
     *
     * @param orderNumber the order to confirm
     * @param jwt         the logged in customer
     * @param auth        used to check if the user is admin
     * @return 200 with the confirmed order
     */
    @PostMapping("/{orderNumber}/confirm")
    public ResponseEntity<OrderDto> confirmOrder(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(service.confirm(orderNumber, Long.valueOf(jwt.getSubject()), isAdmin(auth)));
    }

    /**
     * Cancels the order and releases the reservations.
     *
     * @param orderNumber the order to cancel
     * @param jwt         the logged in customer
     * @param auth        used to check if the user is admin
     * @return 200 with the cancelled order
     */
    @PostMapping("/{orderNumber}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(service.cancel(orderNumber, Long.valueOf(jwt.getSubject()), isAdmin(auth)));
    }

    /**
     * Lists all orders. Admin only.
     *
     * @return 200 with all orders
     */
    @GetMapping
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        return ResponseEntity.ok(service.getAllOrders());
    }

    /**
     * Lists the logged in customer's bought orders, newest first.
     *
     * @param jwt the logged in customer
     * @return 200 with the customer's orders
     */
    @GetMapping("/my")
    public ResponseEntity<List<OrderDto>> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(service.getOrdersByUser(userId));
    }

    /**
     * Fetches one order.
     *
     * @param orderNumber the order to fetch
     * @param jwt         the logged in customer
     * @param auth        used to check if the user is admin
     * @return 200 with the order
     */
    @GetMapping("/{orderNumber}")
    public ResponseEntity<OrderDto> getByOrderNumber(
            @PathVariable String orderNumber,
            @AuthenticationPrincipal Jwt jwt,
            Authentication auth) {
        return ResponseEntity.ok(service.getByOrderNumber(orderNumber, Long.valueOf(jwt.getSubject()), isAdmin(auth)));
    }

    /**
     * Checks if the user has the role {@code ADMIN}.
     *
     * @param auth the logged in user
     * @return {@code true} if the user is admin
     */
    static boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
