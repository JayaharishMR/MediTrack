package com.airtribe.meditrack.enums;

/**
 * Enumeration representing medical specializations available in the MediTrack system.
 *
 * <p>This enum provides type-safe specialization constants, preventing invalid
 * specialization strings and enabling compile-time validation.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public enum Specialization {
    /**
     * Cardiology - Heart and cardiovascular system specialist
     */
    CARDIOLOGY("Cardiology"),

    /**
     * Neurology - Brain and nervous system specialist
     */
    NEUROLOGY("Neurology"),

    /**
     * Pediatrics - Children's health specialist
     */
    PEDIATRICS("Pediatrics"),

    /**
     * Orthopedics - Bone and musculoskeletal system specialist
     */
    ORTHOPEDICS("Orthopedics"),

    /**
     * Dermatology - Skin conditions specialist
     */
    DERMATOLOGY("Dermatology"),

    /**
     * General Medicine - Primary care and general health
     */
    GENERAL_MEDICINE("General Medicine"),

    /**
     * Psychiatry - Mental health specialist
     */
    PSYCHIATRY("Psychiatry"),

    /**
     * Oncology - Cancer treatment specialist
     */
    ONCOLOGY("Oncology"),

    /**
     * Ophthalmology - Eye care specialist
     */
    OPHTHALMOLOGY("Ophthalmology"),

    /**
     * ENT - Ear, Nose, and Throat specialist
     */
    ENT("ENT");

    private final String displayName;

    /**
     * Constructs a Specialization enum constant.
     *
     * @param displayName the human-readable display name
     */
    Specialization(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Gets the human-readable display name of this specialization.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts a string to a Specialization enum constant.
     * Supports both enum name (CARDIOLOGY) and display name (Cardiology).
     * Case-insensitive matching.
     *
     * @param spec the string to convert
     * @return the matching Specialization constant
     * @throws IllegalArgumentException if no matching specialization found
     */
    public static Specialization fromString(String spec) {
        if (spec == null || spec.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialization cannot be null or empty");
        }

        String normalized = spec.trim();

        // Try matching by display name first (case-insensitive)
        for (Specialization s : values()) {
            if (s.displayName.equalsIgnoreCase(normalized)) {
                return s;
            }
        }

        // Try matching by enum name (case-insensitive)
        try {
            return Specialization.valueOf(normalized.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid specialization: '" + spec + "'. Valid values are: " +
                String.join(", ", getAllDisplayNames())
            );
        }
    }

    /**
     * Gets all display names as an array for validation messages.
     *
     * @return array of display names
     */
    private static String[] getAllDisplayNames() {
        Specialization[] values = values();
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
