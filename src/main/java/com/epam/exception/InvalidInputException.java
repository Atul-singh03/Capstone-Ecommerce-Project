package com.epam.exception;

/**
 * Unchecked exception thrown when user-supplied input fails validation
 * (e.g. negative price, blank name, malformed email, invalid quantity).
 */
public class InvalidInputException extends RuntimeException {

    public InvalidInputException(String message) {
        super(message);
    }
}
