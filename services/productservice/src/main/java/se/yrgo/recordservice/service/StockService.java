package se.yrgo.recordservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.recordservice.domain.music.product.MusicProduct;
import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.music.stockitem.MusicProductStockItem;
import se.yrgo.recordservice.messaging.dto.StockReceivedEvent;
import se.yrgo.recordservice.messaging.dto.StockReceivedItem;
import se.yrgo.recordservice.repository.MusicProductRepository;
import se.yrgo.recordservice.repository.MusicProductStockRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class StockService {

    MusicProductStockRepository musicProductStockRepository;
    MusicProductRepository musicProductRepository;

    @Transactional
    public void addMusicStock(
            MusicProduct product,
            Condition mediaCondition,
            Condition sleeveCondition,
            BigDecimal price,
            int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("invalid quantity");
        }

        Optional<MusicProductStockItem> existing =
                musicProductStockRepository
                        .findByMusicProduct_IdAndMediaConditionAndSleeveConditionAndPrice(
                                product.getId(),
                                mediaCondition,
                                sleeveCondition,
                                price
                        );
        if (existing.isPresent()) {

            MusicProductStockItem item = existing.get();

            item.setQuantity(item.getQuantity() + quantity);

        } else {

            MusicProductStockItem item = new MusicProductStockItem();

            item.setMusicProduct(product);
            item.setMediaCondition(mediaCondition);
            item.setSleeveCondition(sleeveCondition);
            item.setQuantity(quantity);
            item.setPrice(price);

            musicProductStockRepository.save(item);
        }
    }

    @Transactional
    public void receiveStock(StockReceivedEvent event) {

        for (StockReceivedItem item : event.items()) {
            MusicProduct product = musicProductRepository
                    .findById(item.musicProductId())
                    .orElseThrow(()->
                            new IllegalArgumentException(
                                    "Product not found"
                            ));

            addMusicStock(
                    product,
                    item.mediaCondition(),
                    item.sleeveCondition(),
                    item.price(),
                    item.quantity()
            );
        }
    }
}
