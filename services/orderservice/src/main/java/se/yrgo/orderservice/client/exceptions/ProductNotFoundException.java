package se.yrgo.orderservice.client.exceptions;

/** Thrown when productservice cannot find a product or stock item. Returned as 404 to the client. */
public class ProductNotFoundException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message what was not found
     */
    public ProductNotFoundException(String message) {
        super(message);
    }
}
