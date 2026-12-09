package se.yrgo.orderservice.client;

import java.util.List;

public record ProductInfo(
                Long id,
                String albumTitle,
                List<String> artists) {

        public String displayName() {
                if (artists == null || artists.isEmpty()) {
                        return albumTitle;
                }
                return String.join(", ", artists) + " - " + albumTitle;
        }
}
