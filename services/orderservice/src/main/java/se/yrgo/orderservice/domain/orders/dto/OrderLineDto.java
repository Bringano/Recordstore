package se.yrgo.orderservice.domain.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
