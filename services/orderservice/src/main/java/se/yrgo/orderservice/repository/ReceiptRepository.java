package se.yrgo.orderservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import se.yrgo.orderservice.domain.receipts.Receipt;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByReceiptNumber(String receiptNumber);

    @Query("SELECT r FROM Receipt r WHERE r.order.orderNumber = :orderNumber")
    Optional<Receipt> findByOrderNumber(@Param("orderNumber") String orderNumber);

    List<Receipt> findByUserId(Long userId);
}
