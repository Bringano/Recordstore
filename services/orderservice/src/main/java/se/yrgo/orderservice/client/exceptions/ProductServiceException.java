package se.yrgo.orderservice.client.exceptions;

/** Thrown when productservice answers with an unexpected error. Returned as 502 to the client. */
public class ProductServiceException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message what went wrong
     */
    public ProductServiceException(String message) {
        super(message);
    }
}
