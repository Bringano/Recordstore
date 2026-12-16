package se.yrgo.orderservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import se.yrgo.orderservice.domain.receipts.Receipt;

/** Database access for {@link Receipt}. */
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    /**
     * Finds a receipt by its public receipt number.
     *
     * @param receiptNumber the receipt number
     * @return the receipt, or empty if not found
     */
    Optional<Receipt> findByReceiptNumber(String receiptNumber);

    /**
     * Finds the receipt for an order.
     *
     * @param orderNumber the order number
     * @return the receipt, or empty if the order has no receipt
     */
    @Query("SELECT r FROM Receipt r WHERE r.order.orderNumber = :orderNumber")
    Optional<Receipt> findByOrderNumber(@Param("orderNumber") String orderNumber);

    /**
     * Finds all receipts for a customer.
     *
     * @param userId id of the customer
     * @return the receipts
     */
    List<Receipt> findByUserId(Long userId);
}
