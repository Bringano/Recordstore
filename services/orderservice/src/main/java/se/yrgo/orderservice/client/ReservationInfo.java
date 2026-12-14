package se.yrgo.orderservice.client;

import java.time.LocalDateTime;

public record ReservationInfo(
        Long reservationId,
        LocalDateTime expiresAt) {
}
