package se.yrgo.orderservice.services.orders;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import se.yrgo.orderservice.client.ProductClient;
import se.yrgo.orderservice.client.ProductInfo;
import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderLine;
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
        for (CreateOrderLineDto line : dto.lines()) {
            ProductInfo p = productClient.getProduct(line.productId());
            order.addLine(new OrderLine(p.productId(), p.productName(), line.quantity(), p.price()));
        }
        return mapper.toDto(orderRepository.save(order));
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
        return mapper.toDto(orderRepository.save(order));
    }

    @Transactional
    public OrderDto cancel(String orderNumber, Long userId, boolean admin) {
        Order order = findOwnedOrder(orderNumber, userId, admin);
        order.cancel();
        return mapper.toDto(orderRepository.save(order));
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
