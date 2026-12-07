package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.StockItem;
import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.music.stockitem.MusicProductStockItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MusicProductStockRepository extends JpaRepository<MusicProductStockItem, Long> {

    Optional<MusicProductStockItem> findByMusicProduct_IdAndMediaConditionAndSleeveConditionAndPrice(
            Long musicProduct,
            Condition mediaCondition,
            Condition sleeveCondition,
            BigDecimal price
    );

    List<MusicProductStockItem> findByMusicProduct_Id(
            Long musicProductId
    );
}
