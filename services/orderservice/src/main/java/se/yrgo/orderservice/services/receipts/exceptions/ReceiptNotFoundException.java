package se.yrgo.orderservice.services.receipts.exceptions;

/** Thrown when a receipt does not exist or belongs to another customer. Returned as 404 to the client. */
public class ReceiptNotFoundException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message what was not found
     */
    public ReceiptNotFoundException(String message) {
        super(message);
    }
}
