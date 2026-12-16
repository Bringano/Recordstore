package se.yrgo.orderservice.controllers.exceptions;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

import se.yrgo.orderservice.client.exceptions.ProductNotFoundException;
import se.yrgo.orderservice.client.exceptions.ProductServiceException;
import se.yrgo.orderservice.services.orders.exceptions.OrderNotFoundException;
import se.yrgo.orderservice.services.purchases.exceptions.PurchaseOrderNotFoundException;
import se.yrgo.orderservice.services.receipts.exceptions.ReceiptNotFoundException;

/**
 * Turns exceptions into HTTP responses with an {@link ErrorResponse} body.
 * <p>
 * Not found gives 404, {@link IllegalArgumentException} gives 400,
 * {@link IllegalStateException} gives 409, errors from productservice give
 * 502 or 503, and anything else gives 500 without internal details.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Returns 404 when an order is not found.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleOrderNotFound(OrderNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Returns 404 when a purchase order is not found.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(PurchaseOrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePurchaseOrderNotFound(PurchaseOrderNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Returns 404 when a receipt is not found.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(ReceiptNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleReceiptNotFound(ReceiptNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Returns 404 when a product or stock item is not found.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(ProductNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Returns 400 for invalid input.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Returns 409 when the action is not allowed in the current state, e.g. confirming a cancelled order.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleConflict(IllegalStateException e) {
        return build(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * Returns 502 when productservice answers with an error.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(ProductServiceException.class)
    public ResponseEntity<ErrorResponse> handleProductService(ProductServiceException e) {
        return build(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    /**
     * Returns 503 when productservice cannot be reached.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleUnavailable(ResourceAccessException e) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Productservice is unavailable");
    }

    /**
     * Returns 500 for all other errors, without stack trace or internal details.
     *
     * @param e the exception
     * @return the error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception e) {
        // Returnera inte stack trace eller intern info till klienten
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    /**
     * Builds an error response.
     *
     * @param status  the HTTP status
     * @param message the message to the client
     * @return the response with an {@link ErrorResponse} body
     */
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message);
        return ResponseEntity.status(status).body(body);
    }
}
