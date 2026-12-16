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

/**
 * A line in an {@link Order}: one product and how many copies of that product
 * are being bought.
 * <p>
 * Product details (name, artists, cover, condition, price) are copied from
 * productservice when the line is created, so the order still shows what the
 * customer bought even if the product changes later.
 */
@Entity
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The product's id in productservice.
     */
    @Column(nullable = false, updatable = false)
    private Long productId;

    /**
     * Id of the specific stock item in productservice that is reserved for this
     * line.
     */
    @Column(nullable = false, updatable = false)
    private Long stockItemId;

    /**
     * Id of the reservation in productservice, used to confirm or release it.
     */
    @Column(nullable = false, updatable = false)
    private Long reservationId;

    /**
     * When the reservation runs out and the item is released back to stock.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime reservationExpiresAt;

    /** Display name, e.g. "Artist - Album", copied from productservice. */
    @Column(nullable = false, updatable = false)
    private String productName;

    /** The product's article number. May be {@code null}. */
    @Column(updatable = false)
    private String articleNumber;

    /** The album title. May be {@code null}. */
    @Column(updatable = false)
    private String albumTitle;

    /** The artists in display order. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_line_artists", joinColumns = @JoinColumn(name = "order_line_id"))
    @OrderColumn(name = "position")
    @Column(name = "artist", nullable = false)
    private List<String> artists = new ArrayList<>();

    /** URL to the cover image. May be {@code null}. */
    @Column(updatable = false)
    private String coverImageUrl;

    /**
     * Grading of the record itself, e.g. "VG+". May be {@code null}.
     */
    @Column(updatable = false)
    private String mediaCondition;

    /**
     * Grading of the sleeve/cover. May be {@code null}.
     */
    @Column(updatable = false)
    private String sleeveCondition;

    /** Number of copies, always greater than 0. */
    @Column(nullable = false, updatable = false)
    private int quantity;

    /**
     * Price per copy in SEK at the time of the order (sale price if there was
     * one).
     */
    @Column(nullable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /** Used by JPA only. */
    protected OrderLine() {
    }

    /**
     * Creates a line for a reserved product.
     *
     * @param productId            id of the product in productservice
     * @param stockItemId          id of the reserved stock item
     * @param reservationId        id of the reservation in productservice
     * @param reservationExpiresAt when the reservation runs out
     * @param productName          product name at the time of the order
     * @param quantity             number of copies, must be greater than 0
     * @param price                price per copy in SEK, must not be negative
     * @throws IllegalArgumentException if quantity is 0 or less, or price is
     *                                  negative
     * @throws NullPointerException     if any id, the expiry time, the name or the
     *                                  price is {@code null}
     */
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

    /**
     * Sets the details that are to be displayed from the product.
     * 
     * @param articleNumber the product's article number
     * @param albumTitle    the album title
     * @param artists       the artists in display order, {@code null} gives an
     *                      empty list
     * @param coverImageUrl URL to the cover image
     */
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

    /**
     * Sets the condition grading for second-hand products.
     * 
     * @param mediaCondition  grading of the record
     * @param sleeveCondition grading of the sleeve
     */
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
