package se.yrgo.orderservice.services.orders.exceptions;

/** Thrown when an order does not exist or belongs to another customer. Returned as 404 to the client. */
public class OrderNotFoundException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message what was not found
     */
    public OrderNotFoundException(String message) {
        super(message);
    }
}
