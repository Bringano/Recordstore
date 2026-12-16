package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * An order line used in {@link OrderDto}.
 * 
 * @param productId            the id of the product from productservice
 * @param stockItemId          the id of the stockitem from productservice
 * @param reservationId        the id of the reservation from productservice
 * @param reservationExpiresAt the time the reservation expires in UTC
 * @param productName          the name of the product
 * @param articleNumber        the article number of the product
 * @param albumTitle           the album title
 * @param artists              the artists on the album
 * @param coverImageUrl        the URL to the cover image
 * @param mediaCondition       the condition of the record
 * @param sleeveCondition      the condition of the sleeve
 * @param quantity             the amount of copies
 * @param price                price per copy in SEK
 */
public record OrderLineDto(
                Long productId,
                Long stockItemId,
                Long reservationId,
                Instant reservationExpiresAt,
                String productName,
                String articleNumber,
                String albumTitle,
                List<String> artists,
                String coverImageUrl,
                String mediaCondition,
                String sleeveCondition,
                int quantity,
                BigDecimal price) {
}
