package se.yrgo.orderservice.domain.orders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;

@Entity
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long productId;

    @Column(nullable = false, updatable = false)
    private Long stockItemId;

    @Column(nullable = false, updatable = false)
    private Long reservationId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime reservationExpiresAt;

    @Column(nullable = false, updatable = false)
    private String productName;

    @Column(updatable = false)
    private String articleNumber;

    @Column(updatable = false)
    private String albumTitle;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_line_artists", joinColumns = @JoinColumn(name = "order_line_id"))
    @OrderColumn(name = "position")
    @Column(name = "artist", nullable = false)
    private List<String> artists = new ArrayList<>();

    @Column(updatable = false)
    private String coverImageUrl;

    @Column(updatable = false)
    private String mediaCondition;

    @Column(updatable = false)
    private String sleeveCondition;

    @Column(nullable = false, updatable = false)
    private int quantity;

    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal price;

    protected OrderLine() {
    }

    public OrderLine(
            Long productId,
            Long stockItemId,
            Long reservationId,
            LocalDateTime reservationExpiresAt,
            String productName,
            int quantity,
            BigDecimal price) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("price must be >= 0");
        }
        this.productId = Objects.requireNonNull(productId);
        this.stockItemId = Objects.requireNonNull(stockItemId);
        this.reservationId = Objects.requireNonNull(reservationId);
        this.reservationExpiresAt = Objects.requireNonNull(reservationExpiresAt);
        this.productName = Objects.requireNonNull(productName);
        this.quantity = quantity;
        this.price = price;
    }

    public void describeProduct(
            String articleNumber,
            String albumTitle,
            List<String> artists,
            String coverImageUrl) {
        this.articleNumber = articleNumber;
        this.albumTitle = albumTitle;
        this.artists = artists == null ? new ArrayList<>() : new ArrayList<>(artists);
        this.coverImageUrl = coverImageUrl;
    }

    public void describeCondition(String mediaCondition, String sleeveCondition) {
        this.mediaCondition = mediaCondition;
        this.sleeveCondition = sleeveCondition;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getStockItemId() {
        return stockItemId;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public LocalDateTime getReservationExpiresAt() {
        return reservationExpiresAt;
    }

    public String getProductName() {
        return productName;
    }

    public String getArticleNumber() {
        return articleNumber;
    }

    public String getAlbumTitle() {
        return albumTitle;
    }

    public List<String> getArtists() {
        return artists;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public String getMediaCondition() {
        return mediaCondition;
    }

    public String getSleeveCondition() {
        return sleeveCondition;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
