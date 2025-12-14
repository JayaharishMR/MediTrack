package com.airtribe.meditrack.enums;

/**
 * Enumeration representing possible states of an appointment in the MediTrack system.
 *
 * <p>This enum provides type-safe status constants for appointment lifecycle management,
 * ensuring only valid status transitions occur.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public enum AppointmentStatus {
    /**
     * Appointment has been scheduled but not yet confirmed
     */
    SCHEDULED("Scheduled"),

    /**
     * Appointment has been confirmed by both doctor and patient
     */
    CONFIRMED("Confirmed"),

    /**
     * Appointment is currently in progress
     */
    IN_PROGRESS("In Progress"),

    /**
     * Appointment has been completed successfully
     */
    COMPLETED("Completed"),

    /**
     * Appointment has been cancelled
     */
    CANCELLED("Cancelled"),

    /**
     * Patient did not show up for the appointment
     */
    NO_SHOW("No Show");

    private final String displayName;

    /**
     * Constructs an AppointmentStatus enum constant.
     *
     * @param displayName the human-readable display name
     */
    AppointmentStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Gets the human-readable display name of this status.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts a string to an AppointmentStatus enum constant.
     * Supports both enum name (SCHEDULED) and display name (Scheduled).
     * Case-insensitive matching.
     *
     * @param status the string to convert
     * @return the matching AppointmentStatus constant
     * @throws IllegalArgumentException if no matching status found
     */
    public static AppointmentStatus fromString(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment status cannot be null or empty");
        }

        String normalized = status.trim();

        // Try matching by display name first (case-insensitive)
        for (AppointmentStatus s : values()) {
            if (s.displayName.equalsIgnoreCase(normalized)) {
                return s;
            }
        }

        // Try matching by enum name (case-insensitive)
        try {
            return AppointmentStatus.valueOf(normalized.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid appointment status: '" + status + "'. Valid values are: " +
                String.join(", ", getAllDisplayNames())
            );
        }
    }

    /**
     * Checks if this status represents a terminal state (completed or cancelled).
     *
     * @return true if appointment is in a terminal state
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED || this == NO_SHOW;
    }

    /**
     * Checks if this status allows modification of appointment details.
     *
     * @return true if appointment can be modified
     */
    public boolean isModifiable() {
        return this == SCHEDULED || this == CONFIRMED;
    }

    /**
     * Gets all display names as an array for validation messages.
     *
     * @return array of display names
     */
    private static String[] getAllDisplayNames() {
        AppointmentStatus[] values = values();
        String[] names = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            names[i] = values[i].displayName;
        }
        return names;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
