package se.yrgo.recordservice.dto.reservation;

import java.time.LocalDateTime;

public record ReservationResponse(Long reservationId, LocalDateTime expiresAt) {
}
