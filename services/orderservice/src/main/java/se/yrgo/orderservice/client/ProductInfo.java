package se.yrgo.orderservice.client;

import java.util.List;

public record ProductInfo(
                Long id,
                String articleNumber,
                String albumTitle,
                List<String> artists,
                String coverImageUrl) {

        public String displayName() {
                if (artists == null || artists.isEmpty()) {
                        return albumTitle;
                }
                return String.join(", ", artists) + " - " + albumTitle;
        }
}
