package se.yrgo.orderservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import se.yrgo.orderservice.domain.purchases.PurchaseOrder;

/** Database access for {@link PurchaseOrder}. */
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    /**
     * Finds a purchase order by its public number.
     *
     * @param purchaseOrderNumber the purchase order number
     * @return the purchase order, or empty if not found
     */
    Optional<PurchaseOrder> findByPurchaseOrderNumber(String purchaseOrderNumber);
}
