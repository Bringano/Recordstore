package se.yrgo.orderservice.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import se.yrgo.orderservice.domain.orders.Order;
import se.yrgo.orderservice.domain.orders.OrderStatus;

/** Database access for {@link Order}. */
public interface OrderRepository extends JpaRepository<Order, Long> {
    /**
     * Finds an order by its public order number.
     *
     * @param orderNumber the order number
     * @return the order, or empty if not found
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * Finds all orders for a customer, in any status.
     *
     * @param userId id of the customer
     * @return the orders
     */
    List<Order> findByUserId(Long userId);

    /**
     * Finds all orders with a status.
     *
     * @param status the status
     * @return the orders
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Finds orders with a status where at least one line's reservation expires before a time.
     * Used to cancel orders whose reservations have run out.
     *
     * @param status the status, usually {@link OrderStatus#CREATED}
     * @param time   the time to compare with
     * @return the orders, without duplicates
     */
    List<Order> findDistinctByStatusAndLinesReservationExpiresAtBefore(OrderStatus status, LocalDateTime time);

    /**
     * Finds a customer's orders with any of the given statuses, newest first.
     *
     * @param userId   id of the customer
     * @param statuses the statuses to include
     * @return the orders
     */
    List<Order> findByUserIdAndStatusInOrderByCreatedAtDesc(Long userId, Collection<OrderStatus> statuses);
}
