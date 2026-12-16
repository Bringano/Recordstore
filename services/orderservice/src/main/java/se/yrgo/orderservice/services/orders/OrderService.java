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

/**
 * Handles the checkout flow for customer orders.
 * <p>
 * Creating an order reserves the products in productservice. Confirming the
 * order completes the reservations, cancelling releases them. Orders whose
 * reservations run out are cancelled by {@link ExpiredOrderCanceller}.
 */
@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderMapper mapper;

    /**
     * Creates the service.
     *
     * @param orderRepository where orders are stored
     * @param productClient   used to read products and handle reservations
     * @param mapper          maps orders to DTOs
     */
    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            OrderMapper mapper) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.mapper = mapper;
    }

    /**
     * Creates an order and reserves every line in productservice.
     * <p>
     * All input is checked before anything is reserved. If a line fails, the
     * reservations already made are cancelled again.
     *
     * @param dto the customer and the products to order
     * @return the created order with status {@link OrderStatus#CREATED}
     * @throws IllegalArgumentException if a line misses an id or has quantity 0 or less
     * @throws ProductNotFoundException if a product or stock item does not exist
     * @throws IllegalStateException    if a product could not be reserved
     */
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

    /**
     * Buys the order: confirms it and completes the reservations in productservice.
     *
     * @param orderNumber the order to confirm
     * @param userId      the logged in customer
     * @param admin       {@code true} if the user is admin and may confirm any order
     * @return the confirmed order
     * @throws OrderNotFoundException if the order does not exist or belongs to someone else
     * @throws IllegalStateException  if a reservation expires within 30 seconds,
     *                                or the order is not {@link OrderStatus#CREATED}
     */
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

    /**
     * Cancels the order and releases the reservations.
     *
     * @param orderNumber the order to cancel
     * @param userId      the logged in customer
     * @param admin       {@code true} if the user is admin and may cancel any order
     * @return the cancelled order
     * @throws OrderNotFoundException if the order does not exist or belongs to someone else
     * @throws IllegalStateException  if the order is not {@link OrderStatus#CREATED}
     */
    @Transactional
    public OrderDto cancel(String orderNumber, Long userId, boolean admin) {
        Order order = findOwnedOrder(orderNumber, userId, admin);
        order.cancel();
        order.getLines().forEach(l -> cancelQuietly(l.getReservationId()));
        return mapper.toDto(orderRepository.save(order));
    }

    /**
     * Cancels all {@link OrderStatus#CREATED} orders where a reservation has run out.
     *
     * @return the number of cancelled orders
     */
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

    /**
     * Cancels a reservation and only logs if it fails. The reservation runs out by itself anyway.
     *
     * @param reservationId id of the reservation
     */
    private void cancelQuietly(Long reservationId) {
        try {
            productClient.cancelReservation(reservationId);
        } catch (RuntimeException e) {
            // Reservationen går ut av sig själv efter 15 min
            logger.warn("Could not cancel reservation {}", reservationId, e);
        }
    }

    /**
     * Lists all orders in any status. Used by admins.
     *
     * @return all orders
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    /**
     * Fetches one order.
     *
     * @param orderNumber the order to fetch
     * @param userId      the logged in customer
     * @param admin       {@code true} if the user is admin and may see any order
     * @return the order
     * @throws OrderNotFoundException if the order does not exist or belongs to someone else
     */
    @Transactional(readOnly = true)
    public OrderDto getByOrderNumber(String orderNumber, Long userId, boolean admin) {
        return mapper.toDto(findOwnedOrder(orderNumber, userId, admin));
    }

    /**
     * Lists a customer's bought orders ({@link OrderStatus#CONFIRMED} and
     * {@link OrderStatus#COMPLETED}), newest first.
     *
     * @param userId id of the customer
     * @return the orders
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository
                .findByUserIdAndStatusInOrderByCreatedAtDesc(
                        userId, List.of(OrderStatus.CONFIRMED, OrderStatus.COMPLETED))
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    /**
     * Finds a specific stock item for a product.
     *
     * @param productId   id of the product
     * @param stockItemId id of the stock item
     * @return the stock item
     * @throws ProductNotFoundException if the stock item does not belong to the product
     */
    private StockInfo findStock(Long productId, Long stockItemId) {
        return productClient.getStock(productId).stream()
                .filter(s -> s.stockItemId().equals(stockItemId))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(
                        "Stock item " + stockItemId + " not found for product " + productId));
    }

    /**
     * Finds an order by its order number.
     *
     * @param orderNumber the order number
     * @return the order
     * @throws OrderNotFoundException if the order does not exist
     */
    private Order findOrder(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order " + orderNumber + " not found"));
    }

    /**
     * Finds an order and checks that the user may see it.
     * Gives "not found" for other customers' orders, so it does not reveal that they exist.
     *
     * @param orderNumber the order number
     * @param userId      the logged in customer
     * @param admin       {@code true} if the user is admin
     * @return the order
     * @throws OrderNotFoundException if the order does not exist or belongs to someone else
     */
    private Order findOwnedOrder(String orderNumber, Long userId, boolean admin) {
        Order order = findOrder(orderNumber);
        if (!admin && !order.getUserId().equals(userId)) {
            throw new OrderNotFoundException("Order " + orderNumber + " not found");
        }
        return order;
    }
}
