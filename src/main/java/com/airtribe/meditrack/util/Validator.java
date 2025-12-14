package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Centralized validation utility for the MediTrack application.
 *
 * <p>This class consolidates all validation logic that was previously scattered across
 * entity classes, providing a single source of truth for validation rules and ensuring
 * consistency across the application.</p>
 *
 * <p><strong>Design Decision:</strong> Final class with private constructor (utility pattern)
 * to prevent instantiation and inheritance.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public final class Validator {

    // Precompiled patterns for better performance
    private static final Pattern CONTACT_PATTERN_COMPILED =
        Pattern.compile(Constants.CONTACT_PATTERN);
    private static final Pattern EMAIL_PATTERN_COMPILED =
        Pattern.compile(Constants.EMAIL_PATTERN);
    private static final Pattern BLOOD_GROUP_PATTERN_COMPILED =
        Pattern.compile(Constants.BLOOD_GROUP_PATTERN);

    /**
     * Private constructor to prevent instantiation.
     *
     * @throws AssertionError if instantiation is attempted
     */
    private Validator() {
        throw new AssertionError("Utility class should not be instantiated");
    }

    // ==================== NAME VALIDATION ====================

    /**
     * Validates a name field (person name, condition name, etc.).
     *
     * <p>Rules:
     * <ul>
     *   <li>Cannot be null</li>
     *   <li>Cannot be empty or whitespace-only</li>
     *   <li>Length must be between MIN_NAME_LENGTH and MAX_NAME_LENGTH</li>
     * </ul>
     *
     * @param name the name to validate
     * @param fieldName the name of the field being validated (for error messages)
     * @return trimmed name if valid
     * @throws InvalidDataException if validation fails
     */
    public static String validateName(String name, String fieldName) {
        if (name == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }

        String trimmed = name.trim();

        if (trimmed.isEmpty()) {
            throw new InvalidDataException(fieldName + " cannot be empty");
        }

        if (trimmed.length() < Constants.MIN_NAME_LENGTH) {
            throw new InvalidDataException(
                fieldName + " must be at least " + Constants.MIN_NAME_LENGTH + " characters long"
            );
        }

        if (trimmed.length() > Constants.MAX_NAME_LENGTH) {
            throw new InvalidDataException(
                fieldName + " cannot exceed " + Constants.MAX_NAME_LENGTH + " characters"
            );
        }

        return trimmed;
    }

    // ==================== CONTACT VALIDATION ====================

    /**
     * Validates a contact number.
     *
     * <p>Rules:
     * <ul>
     *   <li>Cannot be null</li>
     *   <li>Must be exactly 10 digits</li>
     *   <li>Must contain only numeric characters</li>
     * </ul>
     *
     * @param contact the contact number to validate
     * @return the contact number if valid
     * @throws InvalidDataException if validation fails
     */
    public static String validateContact(String contact) {
        if (contact == null) {
            throw new InvalidDataException("Contact number cannot be null");
        }

        if (!CONTACT_PATTERN_COMPILED.matcher(contact).matches()) {
            throw new InvalidDataException(Constants.ERROR_INVALID_CONTACT);
        }

        return contact;
    }

    // ==================== EMAIL VALIDATION ====================

    /**
     * Validates an email address.
     *
     * <p>Rules:
     * <ul>
     *   <li>Cannot be null</li>
     *   <li>Must match basic email format (user@domain)</li>
     *   <li>Domain must contain at least one dot</li>
     * </ul>
     *
     * @param email the email address to validate
     * @return trimmed email if valid
     * @throws InvalidDataException if validation fails
     */
    public static String validateEmail(String email) {
        if (email == null) {
            throw new InvalidDataException("Email cannot be null");
        }

        String trimmed = email.trim();

        if (trimmed.isEmpty()) {
            throw new InvalidDataException("Email cannot be empty");
        }

        if (!EMAIL_PATTERN_COMPILED.matcher(trimmed).matches()) {
            throw new InvalidDataException(Constants.ERROR_INVALID_EMAIL);
        }

        return trimmed;
    }

    // ==================== AGE VALIDATION ====================

    /**
     * Validates a patient's age.
     *
     * <p>Rules:
     * <ul>
     *   <li>Must be between MIN_AGE and MAX_AGE (inclusive)</li>
     * </ul>
     *
     * @param age the age to validate
     * @return the age if valid
     * @throws InvalidDataException if validation fails
     */
    public static int validateAge(int age) {
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new InvalidDataException(Constants.ERROR_INVALID_AGE);
        }
        return age;
    }

    // ==================== EXPERIENCE VALIDATION ====================

    /**
     * Validates years of experience for a doctor.
     *
     * <p>Rules:
     * <ul>
     *   <li>Must be between MIN_EXPERIENCE and MAX_EXPERIENCE (inclusive)</li>
     * </ul>
     *
     * @param years the years of experience to validate
     * @return the years if valid
     * @throws InvalidDataException if validation fails
     */
    public static int validateExperience(int years) {
        if (years < Constants.MIN_EXPERIENCE || years > Constants.MAX_EXPERIENCE) {
            throw new InvalidDataException(Constants.ERROR_INVALID_EXPERIENCE);
        }
        return years;
    }

    // ==================== FEE VALIDATION ====================

    /**
     * Validates a consultation fee.
     *
     * <p>Rules:
     * <ul>
     *   <li>Must be between MIN_CONSULTATION_FEE and MAX_CONSULTATION_FEE (inclusive)</li>
     * </ul>
     *
     * @param fee the consultation fee to validate
     * @return the fee if valid
     * @throws InvalidDataException if validation fails
     */
    public static double validateConsultationFee(double fee) {
        if (fee < Constants.MIN_CONSULTATION_FEE || fee > Constants.MAX_CONSULTATION_FEE) {
            throw new InvalidDataException(Constants.ERROR_INVALID_FEE);
        }
        return fee;
    }

    // ==================== BLOOD GROUP VALIDATION ====================

    /**
     * Validates a blood group.
     *
     * <p>Rules:
     * <ul>
     *   <li>Cannot be null or empty</li>
     *   <li>Must match pattern: A+, A-, B+, B-, AB+, AB-, O+, O-</li>
     * </ul>
     *
     * @param bloodGroup the blood group to validate
     * @return trimmed blood group if valid
     * @throws InvalidDataException if validation fails
     */
    public static String validateBloodGroup(String bloodGroup) {
        if (bloodGroup == null) {
            throw new InvalidDataException("Blood group cannot be null");
        }

        String trimmed = bloodGroup.trim().toUpperCase();

        if (trimmed.isEmpty()) {
            throw new InvalidDataException("Blood group cannot be empty");
        }

        if (!BLOOD_GROUP_PATTERN_COMPILED.matcher(trimmed).matches()) {
            throw new InvalidDataException(
                "Invalid blood group: '" + bloodGroup + "'. Valid values are: " +
                String.join(", ", Constants.VALID_BLOOD_GROUPS)
            );
        }

        return trimmed;
    }

    // ==================== DATE/TIME VALIDATION ====================

    /**
     * Validates a date is not null and not in the far future.
     *
     * @param date the date to validate
     * @param fieldName the name of the field being validated
     * @return the date if valid
     * @throws InvalidDataException if validation fails
     */
    public static LocalDate validateDate(LocalDate date, String fieldName) {
        if (date == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }

        // Reasonable check: date should not be more than 1 year in the future
        LocalDate maxDate = LocalDate.now().plusYears(1);
        if (date.isAfter(maxDate)) {
            throw new InvalidDataException(
                fieldName + " cannot be more than 1 year in the future"
            );
        }

        return date;
    }

    /**
     * Validates a date-time is not null and is in the future.
     *
     * @param dateTime the date-time to validate
     * @param fieldName the name of the field being validated
     * @return the date-time if valid
     * @throws InvalidDataException if validation fails
     */
    public static LocalDateTime validateFutureDateTime(LocalDateTime dateTime, String fieldName) {
        if (dateTime == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }

        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidDataException(fieldName + " must be in the future");
        }

        return dateTime;
    }

    /**
     * Validates a date-time is not null.
     *
     * @param dateTime the date-time to validate
     * @param fieldName the name of the field being validated
     * @return the date-time if valid
     * @throws InvalidDataException if validation fails
     */
    public static LocalDateTime validateDateTime(LocalDateTime dateTime, String fieldName) {
        if (dateTime == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }
        return dateTime;
    }

    // ==================== AMOUNT VALIDATION ====================

    /**
     * Validates a monetary amount is non-negative.
     *
     * @param amount the amount to validate
     * @param fieldName the name of the field being validated
     * @return the amount if valid
     * @throws InvalidDataException if validation fails
     */
    public static double validateNonNegativeAmount(double amount, String fieldName) {
        if (amount < 0) {
            throw new InvalidDataException(fieldName + " cannot be negative");
        }
        return amount;
    }

    /**
     * Validates a monetary amount is positive (greater than zero).
     *
     * @param amount the amount to validate
     * @param fieldName the name of the field being validated
     * @return the amount if valid
     * @throws InvalidDataException if validation fails
     */
    public static double validatePositiveAmount(double amount, String fieldName) {
        if (amount <= 0) {
            throw new InvalidDataException(fieldName + " must be greater than zero");
        }
        return amount;
    }

    // ==================== STRING VALIDATION ====================

    /**
     * Validates a string field is not null or empty, with optional length constraint.
     *
     * @param value the string to validate
     * @param fieldName the name of the field being validated
     * @param maxLength maximum allowed length (0 for no limit)
     * @return trimmed string if valid
     * @throws InvalidDataException if validation fails
     */
    public static String validateString(String value, String fieldName, int maxLength) {
        if (value == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            throw new InvalidDataException(fieldName + " cannot be empty");
        }

        if (maxLength > 0 && trimmed.length() > maxLength) {
            throw new InvalidDataException(
                fieldName + " cannot exceed " + maxLength + " characters"
            );
        }

        return trimmed;
    }

    /**
     * Validates an optional string field (can be null, but if provided must not be empty).
     *
     * @param value the string to validate
     * @param fieldName the name of the field being validated
     * @param maxLength maximum allowed length (0 for no limit)
     * @return trimmed string if valid, or null if input was null
     * @throws InvalidDataException if validation fails
     */
    public static String validateOptionalString(String value, String fieldName, int maxLength) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        if (trimmed.isEmpty()) {
            return null; // Treat empty as null for optional fields
        }

        if (maxLength > 0 && trimmed.length() > maxLength) {
            throw new InvalidDataException(
                fieldName + " cannot exceed " + maxLength + " characters"
            );
        }

        return trimmed;
    }

    // ==================== ID VALIDATION ====================

    /**
     * Validates an ID field matches the expected format.
     *
     * @param id the ID to validate
     * @param prefix expected prefix (e.g., "DOC-", "PAT-")
     * @param fieldName the name of the field being validated
     * @return the ID if valid
     * @throws InvalidDataException if validation fails
     */
    public static String validateId(String id, String prefix, String fieldName) {
        if (id == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }

        if (!id.startsWith(prefix)) {
            throw new InvalidDataException(
                fieldName + " must start with '" + prefix + "'"
            );
        }

        String numberPart = id.substring(prefix.length());
        if (numberPart.length() != Constants.ID_NUMBER_LENGTH) {
            throw new InvalidDataException(
                fieldName + " must have " + Constants.ID_NUMBER_LENGTH + " digits after prefix"
            );
        }

        try {
            Integer.parseInt(numberPart);
        } catch (NumberFormatException e) {
            throw new InvalidDataException(
                fieldName + " must contain only digits after prefix"
            );
        }

        return id;
    }

    // ==================== OBJECT VALIDATION ====================

    /**
     * Validates an object is not null.
     *
     * @param object the object to validate
     * @param fieldName the name of the field being validated
     * @param <T> the type of the object
     * @return the object if valid
     * @throws InvalidDataException if validation fails
     */
    public static <T> T validateNotNull(T object, String fieldName) {
        if (object == null) {
            throw new InvalidDataException(fieldName + " cannot be null");
        }
        return object;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Checks if a string is null or empty (after trimming).
     *
     * @param value the string to check
     * @return true if null or empty
     */
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Checks if a string is a valid numeric value.
     *
     * @param value the string to check
     * @return true if valid number
     */
    public static boolean isNumeric(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a string is a valid integer value.
     *
     * @param value the string to check
     * @return true if valid integer
     */
    public static boolean isInteger(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
