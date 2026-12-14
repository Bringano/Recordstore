package se.yrgo.recordservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.recordservice.domain.stockitem.ItemType;
import se.yrgo.recordservice.domain.stockitem.StockItem;
import se.yrgo.recordservice.domain.music.product.MusicProduct;
import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.music.stockitem.MusicProductStockItem;
import se.yrgo.recordservice.domain.reservation.Reservation;
import se.yrgo.recordservice.domain.reservation.ReservationStatus;
import se.yrgo.recordservice.dto.product.AddMusicStockRequest;
import se.yrgo.recordservice.dto.product.MusicStockResponse;
import se.yrgo.recordservice.messaging.dto.StockReceivedEvent;
import se.yrgo.recordservice.messaging.dto.StockReceivedItem;
import se.yrgo.recordservice.repository.MusicProductRepository;
import se.yrgo.recordservice.repository.MusicProductStockRepository;
import se.yrgo.recordservice.repository.ReservationRepository;
import se.yrgo.recordservice.repository.StockItemRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private final MusicProductStockRepository musicProductStockRepository;
    private final MusicProductRepository musicProductRepository;
    private final StockItemRepository stockItemRepository;
    private final ReservationRepository reservationRepository;
    private final CampaignPricingService campaignPricingService;

    public StockService(
            MusicProductStockRepository musicProductStockRepository,
            MusicProductRepository musicProductRepository, StockItemRepository stockItemRepository, ReservationRepository reservationRepository, CampaignPricingService campaignPricingService) {

        this.musicProductStockRepository = musicProductStockRepository;
        this.musicProductRepository = musicProductRepository;
        this.stockItemRepository = stockItemRepository;
        this.reservationRepository = reservationRepository;
        this.campaignPricingService = campaignPricingService;
    }

    @Transactional
    public void addMusicStock(Long productId, AddMusicStockRequest request) {

        MusicProduct product = musicProductRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Music product not found"));

        if (request.itemType() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "item type is required");
        }

        if (request.quantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "quantity must be positive");
        }

        if (request.price() == null || request.price().signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Price must be greater than zero"
            );
        }

        Condition mediaCondition = request.itemType() == ItemType.NEW
                ? Condition.NEW
                : request.mediaCondition();

        Condition sleeveCondition = request.itemType() == ItemType.NEW
                ? Condition.NEW
                : request.sleeveCondition();

        if (mediaCondition == null || sleeveCondition == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Conditions are required for second hand records"
            );

        }

        saveMusicStock(
                product,
                mediaCondition,
                sleeveCondition,
                request.itemType(),
                request.price(),
                request.quantity()
        );
    }


    private void saveMusicStock(
            MusicProduct product,
            Condition mediaCondition,
            Condition sleeveCondition,
            ItemType itemType,
            BigDecimal price,
            int quantity) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "invalid quantity");
        }

        Optional<MusicProductStockItem> existing =
                musicProductStockRepository
                        .findByMusicProduct_IdAndMediaConditionAndSleeveConditionAndItemTypeAndPrice(
                                product.getId(),
                                mediaCondition,
                                sleeveCondition,
                                itemType,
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
            item.setItemType(itemType);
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
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Product not found"
                            ));

            saveMusicStock(
                    product,
                    item.mediaCondition(),
                    item.sleeveCondition(),
                    item.itemType(),
                    item.price(),
                    item.quantity()
            );
        }
    }

    @Transactional
    public Reservation reserveStock(Long stockItemId, int quantity) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be positive"
            );
        }

        StockItem item = stockItemRepository
                .findLockedById(stockItemId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Stock item not found"
                        ));

        int available = item.getQuantity()
                - item.getReservedQuantity();

        if (available < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough stock available"
            );
        }

        item.setReservedQuantity(
                item.getReservedQuantity() + quantity
        );

        Reservation reservation = new Reservation();

        reservation.setStockItem(item);
        reservation.setQuantity(quantity);
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setExpiresAt(
                LocalDateTime.now(ZoneId.of("Europe/Zurich")).plusMinutes(15)
        );

        return reservationRepository.save(reservation);
    }

    @Transactional
    public void completeReservation(Long reservationId) {

        Reservation reservation = reservationRepository
                .findLockedById(reservationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Reservation not found"
                        ));

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            return;
        }

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Reservation is not active"
            );
        }

        if (!reservation.getExpiresAt().isAfter(LocalDateTime.now(ZoneId.of("Europe/Zurich")))) {
            throw new IllegalStateException(
                    "Reservation has expired"
            );
        }

        StockItem item = stockItemRepository
                .findLockedById(reservation.getStockItem().getId())
                .orElseThrow();

        int quantity = reservation.getQuantity();

        item.setQuantity(
                item.getQuantity() - quantity
        );

        item.setReservedQuantity(
                item.getReservedQuantity() - quantity
        );

        reservation.setStatus(ReservationStatus.COMPLETED);
    }

    @Transactional
    public void cancelReservation(Long reservationId) {

        Reservation reservation = reservationRepository
                .findLockedById(reservationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Reservation not found"
                        ));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            return;
        }

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Reservation cannot be cancelled"
            );
        }

        StockItem item = stockItemRepository
                .findLockedById(reservation.getStockItem().getId())
                .orElseThrow();

        item.setReservedQuantity(
                item.getReservedQuantity()
                        - reservation.getQuantity()
        );

        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public List<MusicStockResponse> getMusicStock(Long musicProductId) {

        if (!musicProductRepository.existsById(musicProductId)) {
            throw new IllegalArgumentException("Product not found");
        }

        return musicProductStockRepository
                .findByMusicProduct_Id(musicProductId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MusicStockResponse> getAllAvailableStock() {

        return musicProductStockRepository.findAllAvailable()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // HELPER METHODS


    private MusicStockResponse toResponse(MusicProductStockItem stockItem) {

        CampaignPricingService.PriceResult priceResult =
                campaignPricingService.calculatePrice(stockItem);

        return new MusicStockResponse(
                stockItem.getId(),
                stockItem.getMediaCondition(),
                stockItem.getSleeveCondition(),
                priceResult.price(),
                priceResult.effectivePrice(),
                priceResult.campaignId(),
                stockItem.getQuantity(),
                stockItem.getReservedQuantity(),
                stockItem.getAvailableQuantity()
        );
    }

}