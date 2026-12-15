package se.yrgo.orderservice.services.orders;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.client.ProductClient;
import se.yrgo.orderservice.client.ProductInfo;
import se.yrgo.orderservice.client.ReservationInfo;
import se.yrgo.orderservice.client.StockInfo;
import se.yrgo.orderservice.client.exceptions.ProductNotFoundException;
import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderLine;
import se.yrgo.orderservice.domain.orders.OrderStatus;
import se.yrgo.orderservice.domain.orders.dto.OrderDto;
import se.yrgo.orderservice.mapping.OrderMapper;
import se.yrgo.orderservice.repository.OrderRepository;
import se.yrgo.orderservice.services.orders.dto.CreateOrderDto;
import se.yrgo.orderservice.services.orders.dto.CreateOrderLineDto;
import se.yrgo.orderservice.services.orders.exceptions.OrderNotFoundException;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderMapper mapper;

    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            OrderMapper mapper) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.mapper = mapper;
    }

    @Transactional
    public OrderDto createOrder(CreateOrderDto dto) {
        // Kontrollera all indata innan något reserveras
        for (CreateOrderLineDto line : dto.lines()) {
            if (line.productId() == null || line.stockItemId() == null) {
                throw new IllegalArgumentException("productId and stockItemId are required");
            }
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("quantity must be > 0");
            }
        }

        Order order = new Order(dto.userId());
        List<Long> reserved = new ArrayList<>();
        try {
            for (CreateOrderLineDto line : dto.lines()) {
                ProductInfo product = productClient.getProduct(line.productId());
                StockInfo stock = findStock(line.productId(), line.stockItemId());

                // Kontroll + låsning sker i productservice i ett steg
                ReservationInfo reservation = productClient.reserve(stock.stockItemId(), line.quantity());
                reserved.add(reservation.reservationId());

                OrderLine orderLine = new OrderLine(
                        product.id(),
                        stock.stockItemId(),
                        reservation.reservationId(),
                        reservation.expiresAt(),
                        product.displayName(),
                        line.quantity(),
                        stock.effectivePrice());
                orderLine.describeProduct(
                        product.articleNumber(),
                        product.albumTitle(),
                        product.artists(),
                        product.coverImageUrl());
                orderLine.describeCondition(stock.mediaCondition(), stock.sleeveCondition());
                order.addLine(orderLine);
            }
            return mapper.toDto(orderRepository.saveAndFlush(order));
        } catch (RuntimeException e) {
            // Om rad 2 misslyckas ska rad 1:s reservation släppas igen
            reserved.forEach(this::cancelQuietly);
            throw e;
        }
    }

    @Transactional
    public OrderDto confirm(String orderNumber, Long userId, boolean admin) {
        Order order = findOwnedOrder(orderNumber, userId, admin);

        // Kontrollera att ingen reservation har gått ut innan något slutförs
        LocalDateTime deadline = LocalDateTime.now(ZoneId.systemDefault()).plusSeconds(30);
        boolean expired = order.getLines().stream()
                .anyMatch(l -> l.getReservationExpiresAt().isBefore(deadline));
        if (expired) {
            throw new IllegalStateException("Reservation has expired, please cancel and create a new order");
        }

        order.confirm();
        order.getLines().forEach(l -> productClient.completeReservation(l.getReservationId()));
        return mapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public OrderDto cancel(String orderNumber, Long userId, boolean admin) {
        Order order = findOwnedOrder(orderNumber, userId, admin);
        order.cancel();
        order.getLines().forEach(l -> cancelQuietly(l.getReservationId()));
        return mapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public int cancelExpired() {
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        List<Order> expired = orderRepository
                .findDistinctByStatusAndLinesReservationExpiresAtBefore(OrderStatus.CREATED, now);
        for (Order order : expired) {
            order.cancel();
            order.getLines().forEach(l -> cancelQuietly(l.getReservationId()));
        }
        orderRepository.saveAll(expired);
        return expired.size();
    }

    private void cancelQuietly(Long reservationId) {
        try {
            productClient.cancelReservation(reservationId);
        } catch (RuntimeException e) {
            // Reservationen går ut av sig själv efter 15 min
            logger.warn("Could not cancel reservation {}", reservationId, e);
        }
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getByOrderNumber(String orderNumber, Long userId, boolean admin) {
        return mapper.toDto(findOwnedOrder(orderNumber, userId, admin));
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository
                .findByUserIdAndStatusInOrderByCreatedAtDesc(
                        userId, List.of(OrderStatus.CONFIRMED, OrderStatus.COMPLETED))
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    private StockInfo findStock(Long productId, Long stockItemId) {
        return productClient.getStock(productId).stream()
                .filter(s -> s.stockItemId().equals(stockItemId))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(
                        "Stock item " + stockItemId + " not found for product " + productId));
    }

    private Order findOrder(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order " + orderNumber + " not found"));
    }

    private Order findOwnedOrder(String orderNumber, Long userId, boolean admin) {
        Order order = findOrder(orderNumber);
        if (!admin && !order.getUserId().equals(userId)) {
            throw new OrderNotFoundException("Order " + orderNumber + " not found");
        }
        return order;
    }
}
