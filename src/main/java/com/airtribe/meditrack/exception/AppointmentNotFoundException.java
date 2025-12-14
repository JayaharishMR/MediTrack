package com.airtribe.meditrack.exception;

/**
 * Custom exception thrown when an appointment cannot be found in the system.
 * This is a RuntimeException to simplify exception handling while providing
 * clear error messages for missing appointments.
 *
 */
public class AppointmentNotFoundException extends RuntimeException {

    /**
     * Constructs a new AppointmentNotFoundException with the specified detail message.
     *
     * @param message the detail message indicating which appointment was not found
     */
    public AppointmentNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new AppointmentNotFoundException with the specified detail message and cause.
     *
     * @param message the detail message indicating which appointment was not found
     * @param cause the cause of this exception
     */
    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
