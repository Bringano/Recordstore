package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.yrgo.recordservice.domain.reservation.Reservation;
import se.yrgo.recordservice.dto.reservation.CreateReservationRequest;
import se.yrgo.recordservice.dto.reservation.ReservationResponse;
import se.yrgo.recordservice.service.StockService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final StockService stockService;

    public ReservationController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(
            @RequestBody CreateReservationRequest request) {

        Reservation reservation = stockService.reserveStock(
                request.stockItemId(),
                request.quantity()
        );

        return new ReservationResponse(
                reservation.getId(),
                reservation.getExpiresAt()
        );
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable Long id) {

        stockService.completeReservation(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {

        stockService.cancelReservation(id);

        return ResponseEntity.noContent().build();
    }
}
