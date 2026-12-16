package se.yrgo.orderservice.services.purchases.exceptions;

/** Thrown when a purchase order does not exist. Returned as 404 to the client. */
public class PurchaseOrderNotFoundException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message what was not found
     */
    public PurchaseOrderNotFoundException(String message) {
        super(message);
    }
}
