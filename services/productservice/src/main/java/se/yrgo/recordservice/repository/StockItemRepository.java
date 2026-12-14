package se.yrgo.recordservice.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.recordservice.domain.stockitem.StockItem;

import java.util.List;
import java.util.Optional;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockItem s WHERE s.id = :id")
    Optional<StockItem> findLockedById(@Param("id") Long id);

    @Query("""
        SELECT s
        FROM StockItem s
        WHERE s.quantity > s.reservedQuantity
        """)
    List<StockItem> findAllAvailable();
}
