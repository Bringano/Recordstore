package se.yrgo.orderservice.client;

import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import se.yrgo.orderservice.client.exceptions.ProductNotFoundException;
import se.yrgo.orderservice.client.exceptions.ProductServiceException;

/** {@link ProductClient} that calls productservice over HTTP with {@link RestClient}. */
@Component
public class RestProductClient implements ProductClient {
    private final RestClient restClient;

    /**
     * Creates the client.
     *
     * @param restClient client configured with the productservice URL and a service token,
     *                   see {@link RestClientConfig}
     */
    public RestProductClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public ProductInfo getProduct(Long productId) {
        return restClient.get()
                .uri("/api/music-products/{id}", productId)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        (req, res) -> handleProductError(productId, res.getStatusCode()))
                .body(ProductInfo.class);
    }

    @Override
    public List<StockInfo> getStock(Long productId) {
        return restClient.get()
                .uri("/api/music-products/{id}/stock", productId)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        (req, res) -> handleProductError(productId, res.getStatusCode()))
                .body(new ParameterizedTypeReference<List<StockInfo>>() {
                });
    }

    @Override
    public ReservationInfo reserve(Long stockItemId, int quantity) {
        return restClient.post()
                .uri("/api/reservations")
                .body(Map.of("stockItemId", stockItemId, "quantity", quantity))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, resp) -> {
                    throw new IllegalStateException("Could not reserve stock item " + stockItemId
                            + " (status " + resp.getStatusCode().value() + ")");
                })
                .body(ReservationInfo.class);
    }

    @Override
    public void completeReservation(Long reservationId) {
        postReservationAction(reservationId, "complete");
    }

    @Override
    public void cancelReservation(Long reservationId) {
        postReservationAction(reservationId, "cancel");
    }

    /**
     * Sends a reservation action to productservice.
     *
     * @param reservationId id of the reservation
     * @param action        the action, {@code "complete"} or {@code "cancel"}
     * @throws IllegalStateException if productservice answers with an error
     */
    private void postReservationAction(Long reservationId, String action) {
        restClient.post()
                .uri("/api/reservations/{id}/" + action, reservationId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, resp) -> {
                    throw new IllegalStateException("Could not " + action + " reservation " + reservationId
                            + " (status " + resp.getStatusCode().value() + ")");
                })
                .toBodilessEntity();
    }

    /**
     * Turns an error from productservice into an exception.
     *
     * @param productId id of the product that was asked for
     * @param status    the HTTP status productservice answered with
     * @throws se.yrgo.orderservice.client.exceptions.ProductNotFoundException if the status is 404
     * @throws se.yrgo.orderservice.client.exceptions.ProductServiceException  for any other error
     */
    private void handleProductError(Long productId, HttpStatusCode status) {
        if (status.value() == 404) {
            throw new ProductNotFoundException("Product " + productId + " not found");
        }
        throw new ProductServiceException("Productservice answered " + status.value()
                + " for product " + productId);
    }
}
