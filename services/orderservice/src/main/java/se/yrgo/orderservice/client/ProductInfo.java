package se.yrgo.orderservice.client;

import java.util.List;

/**
 * A product as returned by productservice.
 *
 * @param id            id of the product
 * @param articleNumber the product's article number
 * @param albumTitle    the album title
 * @param artists       the artists in display order
 * @param coverImageUrl URL to the cover image
 */
public record ProductInfo(
                Long id,
                String articleNumber,
                String albumTitle,
                List<String> artists,
                String coverImageUrl) {

        /**
         * Builds the name shown to the customer.
         *
         * @return "Artist 1, Artist 2 - Album title", or only the album title if there are no artists
         */
        public String displayName() {
                if (artists == null || artists.isEmpty()) {
                        return albumTitle;
                }
                return String.join(", ", artists) + " - " + albumTitle;
        }
}
