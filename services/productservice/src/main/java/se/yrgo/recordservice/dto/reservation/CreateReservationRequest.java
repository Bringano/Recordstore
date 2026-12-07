package se.yrgo.recordservice.dto.reservation;

public record CreateReservationRequest(Long stockItemId, int quantity) {
}
