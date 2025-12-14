package com.airtribe.meditrack.enums;

/**
 * Enumeration representing the severity level of a medical condition.
 *
 * <p>This enum provides type-safe severity constants for medical condition classification,
 * enabling proper prioritization and treatment planning.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public enum Severity {
    /**
     * Mild condition - Minor symptoms, minimal impact on daily life
     */
    MILD("Mild"),

    /**
     * Moderate condition - Noticeable symptoms, some impact on daily activities
     */
    MODERATE("Moderate"),

    /**
     * Severe condition - Significant symptoms, major impact on quality of life
     */
    SEVERE("Severe"),

    /**
     * Critical condition - Life-threatening, requires immediate medical attention
     */
    CRITICAL("Critical");

    private final String displayName;

    /**
     * Constructs a Severity enum constant.
     *
     * @param displayName the human-readable display name
     */
    Severity(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Gets the human-readable display name of this severity level.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts a string to a Severity enum constant.
     * Supports both enum name (MILD) and display name (Mild).
     * Case-insensitive matching.
     * Returns MODERATE as default if string is null or invalid.
     *
     * @param severity the string to convert
     * @return the matching Severity constant, or MODERATE if invalid
     */
    public static Severity fromString(String severity) {
        if (severity == null || severity.trim().isEmpty()) {
            return MODERATE; // Default to moderate if not specified
        }

        String normalized = severity.trim();

        // Try matching by display name first (case-insensitive)
        for (Severity s : values()) {
            if (s.displayName.equalsIgnoreCase(normalized)) {
                return s;
            }
        }

        // Try matching by enum name (case-insensitive)
        try {
            return Severity.valueOf(normalized.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Return default instead of throwing
            System.err.println("Warning: Invalid severity '" + severity + "', defaulting to MODERATE");
            return MODERATE;
        }
    }

    /**
     * Gets a numeric priority value (higher = more severe).
     *
     * @return priority value (1-4)
     */
    public int getPriority() {
        return ordinal() + 1;
    }

    /**
     * Checks if this severity requires immediate attention.
     *
     * @return true if severity is SEVERE or CRITICAL
     */
    public boolean requiresUrgentCare() {
        return this == SEVERE || this == CRITICAL;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
