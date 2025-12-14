package com.airtribe.meditrack.exception;

/**
 * Custom exception thrown when invalid data is provided to the system.
 * This is a RuntimeException to avoid cluttering code with checked exception handling
 * while still providing meaningful error messages for validation failures.
 *
 */
public class InvalidDataException extends RuntimeException {

    /**
     * Constructs a new InvalidDataException with the specified detail message.
     *
     * @param message the detail message explaining what data was invalid
     */
    public InvalidDataException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidDataException with the specified detail message and cause.
     *
     * @param message the detail message explaining what data was invalid
     * @param cause the cause of this exception
     */
    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
