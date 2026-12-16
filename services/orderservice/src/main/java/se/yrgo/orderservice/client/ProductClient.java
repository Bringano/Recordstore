package se.yrgo.orderservice.client;

import java.util.List;

/**
 * Client for calling productservice.
 * <p>
 * Used to read product and stock information and to handle reservations
 * while a customer goes through the checkout.
 */
public interface ProductClient {
    /**
     * Fetches a product.
     *
     * @param productId id of the product
     * @return the product
     * @throws se.yrgo.orderservice.client.exceptions.ProductNotFoundException if the product does not exist
     */
    ProductInfo getProduct(Long productId);

    /**
     * Fetches all stock items for a product, e.g. new and second-hand copies.
     *
     * @param productId id of the product
     * @return the stock items, may be empty
     * @throws se.yrgo.orderservice.client.exceptions.ProductNotFoundException if the product does not exist
     */
    List<StockInfo> getStock(Long productId);

    /**
     * Reserves copies of a stock item so no one else can buy them.
     *
     * @param stockItemId id of the stock item
     * @param quantity    number of copies to reserve
     * @return the reservation and when it expires
     * @throws IllegalStateException if the copies could not be reserved, e.g. not enough in stock
     */
    ReservationInfo reserve(Long stockItemId, int quantity);

    /**
     * Completes a reservation when the customer buys. The copies are removed from stock.
     *
     * @param reservationId id of the reservation
     * @throws IllegalStateException if productservice refuses
     */
    void completeReservation(Long reservationId);

    /**
     * Cancels a reservation so the copies are available again.
     *
     * @param reservationId id of the reservation
     * @throws IllegalStateException if productservice refuses
     */
    void cancelReservation(Long reservationId);
}
