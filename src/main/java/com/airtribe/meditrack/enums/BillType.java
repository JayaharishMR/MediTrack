package com.airtribe.meditrack.enums;

/**
 * Enumeration representing different types of medical bills in the MediTrack system.
 *
 * <p>This enum provides type-safe bill type constants for billing categorization
 * and financial reporting.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public enum BillType {
    /**
     * Consultation only - Doctor's consultation fee
     */
    CONSULTATION("Consultation"),

    /**
     * Medication only - Prescribed medicines and drugs
     */
    MEDICATION("Medication"),

    /**
     * Tests and diagnostics - Lab tests, imaging, diagnostics
     */
    DIAGNOSTIC("Diagnostic"),

    /**
     * Comprehensive - Includes consultation, medication, and tests
     */
    COMPREHENSIVE("Comprehensive"),

    /**
     * Custom - User-defined billing with custom line items
     */
    CUSTOM("Custom"),

    /**
     * Emergency - Emergency care billing
     */
    EMERGENCY("Emergency"),

    /**
     * Follow-up - Follow-up consultation billing
     */
    FOLLOW_UP("Follow-up");

    private final String displayName;

    /**
     * Constructs a BillType enum constant.
     *
     * @param displayName the human-readable display name
     */
    BillType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Gets the human-readable display name of this bill type.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts a string to a BillType enum constant.
     * Supports both enum name (CONSULTATION) and display name (Consultation).
     * Case-insensitive matching.
     *
     * @param type the string to convert
     * @return the matching BillType constant
     * @throws IllegalArgumentException if no matching bill type found
     */
    public static BillType fromString(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill type cannot be null or empty");
        }

        String normalized = type.trim();

        // Try matching by display name first (case-insensitive)
        for (BillType bt : values()) {
            if (bt.displayName.equalsIgnoreCase(normalized)) {
                return bt;
            }
        }

        // Try matching by enum name (case-insensitive)
        try {
            return BillType.valueOf(normalized.toUpperCase().replace("-", "_"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid bill type: '" + type + "'. Valid values are: " +
                String.join(", ", getAllDisplayNames())
            );
        }
    }

    /**
     * Checks if this bill type typically includes medication costs.
     *
     * @return true if bill type includes medication
     */
    public boolean includesMedication() {
        return this == MEDICATION || this == COMPREHENSIVE || this == CUSTOM;
    }

    /**
     * Checks if this bill type typically includes diagnostic test costs.
     *
     * @return true if bill type includes diagnostics
     */
    public boolean includesDiagnostics() {
        return this == DIAGNOSTIC || this == COMPREHENSIVE || this == CUSTOM;
    }

    /**
     * Gets all display names as an array for validation messages.
     *
     * @return array of display names
     */
    private static String[] getAllDisplayNames() {
        BillType[] values = values();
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
