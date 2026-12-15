package se.yrgo.orderservice.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByUserId(Long userId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findDistinctByStatusAndLinesReservationExpiresAtBefore(OrderStatus status, LocalDateTime time);

    List<Order> findByUserIdAndStatusInOrderByCreatedAtDesc(Long userId, Collection<OrderStatus> statuses);
}
