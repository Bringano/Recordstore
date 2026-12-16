package se.yrgo.orderservice.client;

import java.time.LocalDateTime;

/**
 * A reservation as returned by productservice.
 *
 * @param reservationId id of the reservation
 * @param expiresAt     when the reservation runs out and the copies are released
 */
public record ReservationInfo(
        Long reservationId,
        LocalDateTime expiresAt) {
}
