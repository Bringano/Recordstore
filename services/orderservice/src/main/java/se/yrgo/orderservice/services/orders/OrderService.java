package se.yrgo.orderservice.services.orders;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.client.ProductClient;
import se.yrgo.orderservice.client.ProductInfo;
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
        Order order = new Order(dto.userId());
        List<Long> reserved = new ArrayList<>();
        try {
            for (CreateOrderLineDto line : dto.lines()) {
                ProductInfo product = productClient.getProduct(line.productId());
                StockInfo stock = findStock(line.productId(), line.stockItemId());

                // Kontroll + låsning sker i productservice i ett steg
                Long reservationId = productClient.reserve(stock.stockItemId(), line.quantity());
                reserved.add(reservationId);

                order.addLine(new OrderLine(
                        product.id(),
                        stock.stockItemId(),
                        reservationId,
                        product.displayName(),
                        line.quantity(),
                        stock.price()));
            }
            return mapper.toDto(orderRepository.save(order));
        } catch (RuntimeException e) {
            // Om rad 2 misslyckas ska rad 1:s reservation släppas igen
            reserved.forEach(this::cancelQuietly);
            throw e;
        }
    }

    @Transactional
    public OrderDto addLine(String orderNumber, OrderLine line) {
        Order order = findOrder(orderNumber);
        order.addLine(line);
        return mapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public OrderDto confirm(String orderNumber, Long userId, boolean admin) {
        Order order = findOwnedOrder(orderNumber, userId, admin);
        order.confirm();
        order.getLines().forEach(l -> productClient.completeReservation(l.getReservationId()));
        return mapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public OrderDto cancel(String orderNumber, Long userId, boolean admin) {
        Order order = findOwnedOrder(orderNumber, userId, admin);
        boolean wasReserved = order.getStatus() == OrderStatus.CREATED;
        order.cancel();
        if (wasReserved) {
            order.getLines().forEach(l -> productClient.cancelReservation(l.getReservationId()));
        }
        return mapper.toDto(orderRepository.save(order));
    }

    private void cancelQuietly(Long reservationId) {
        try {
            productClient.cancelReservation(reservationId);
        } catch (RuntimeException ignored) {
            // Reservationen går ut av sig själv efter 15 min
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
        return orderRepository.findByUserId(userId).stream()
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
