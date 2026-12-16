package se.yrgo.userservice.exception;

/**
 * Thrown when an email or username is already in use.
 */
public class UserAlreadyExistsException extends Exception {

    /**
     * Creates the exception.
     *
     * @param message a description of which value is already in use
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
