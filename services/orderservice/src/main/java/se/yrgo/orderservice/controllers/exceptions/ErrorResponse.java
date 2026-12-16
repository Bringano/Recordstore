package se.yrgo.orderservice.controllers.exceptions;

import java.time.Instant;

/**
 * Error body returned by the API.
 *
 * @param timestamp when the error happened (UTC)
 * @param status    HTTP status code, e.g. 404
 * @param error     HTTP status text, e.g. "Not Found"
 * @param message   what went wrong
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message) {
}
