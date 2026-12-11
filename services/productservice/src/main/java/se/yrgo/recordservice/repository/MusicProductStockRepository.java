package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.music.stockitem.MusicProductStockItem;
import se.yrgo.recordservice.domain.stockitem.ItemType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MusicProductStockRepository extends JpaRepository<MusicProductStockItem, Long> {

    Optional<MusicProductStockItem> findByMusicProduct_IdAndMediaConditionAndSleeveConditionAndItemTypeAndPrice(
            Long musicProduct,
            Condition mediaCondition,
            Condition sleeveCondition,
            ItemType itemType,
            BigDecimal price
    );

    List<MusicProductStockItem> findByMusicProduct_Id(
            Long musicProductId
    );

    @Query("""
        SELECT s
        FROM MusicProductStockItem s
        WHERE s.quantity > s.reservedQuantity
        """)
    List<MusicProductStockItem> findAllAvailable();
}
