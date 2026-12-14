package se.yrgo.orderservice.client;

import java.util.List;

public interface ProductClient {
    ProductInfo getProduct(Long productId);

    List<StockInfo> getStock(Long productId);

    ReservationInfo reserve(Long stockItemId, int quantity);

    void completeReservation(Long reservationId);

    void cancelReservation(Long reservationId);
}
