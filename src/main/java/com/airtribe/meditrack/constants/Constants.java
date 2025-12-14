package com.airtribe.meditrack.constants;

/**
 * Central constants class for the MediTrack application.
 *
 * <p>This class consolidates all magic numbers, strings, and configuration values
 * used throughout the application, providing a single source of truth for constants.</p>
 *
 * <p><strong>Design Decision:</strong> This class is final and has a private constructor
 * to prevent instantiation, following the utility class pattern.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public final class Constants {

    /**
     * Private constructor to prevent instantiation.
     *
     * @throws AssertionError if instantiation is attempted via reflection
     */
    private Constants() {
        throw new AssertionError("Constants class should not be instantiated");
    }

    // ==================== TAX AND FINANCIAL CONSTANTS ====================

    /**
     * Default GST (Goods and Services Tax) rate in India.
     * Value: 18%
     */
    public static final double DEFAULT_TAX_RATE = 18.0;

    /**
     * Maximum allowed consultation fee in INR.
     * Value: ₹100,000
     */
    public static final double MAX_CONSULTATION_FEE = 100000.0;

    /**
     * Minimum allowed consultation fee in INR.
     * Value: ₹0
     */
    public static final double MIN_CONSULTATION_FEE = 0.0;

    /**
     * Default consultation fee if not specified (in INR).
     * Value: ₹500
     */
    public static final double DEFAULT_CONSULTATION_FEE = 500.0;

    // ==================== VALIDATION CONSTANTS ====================

    /**
     * Required length for contact numbers (Indian mobile numbers).
     * Value: 10 digits
     */
    public static final int CONTACT_NUMBER_LENGTH = 10;

    /**
     * Minimum valid age for patients.
     * Value: 0 years
     */
    public static final int MIN_AGE = 0;

    /**
     * Maximum valid age for patients.
     * Value: 150 years
     */
    public static final int MAX_AGE = 150;

    /**
     * Minimum years of experience for doctors.
     * Value: 0 years
     */
    public static final int MIN_EXPERIENCE = 0;

    /**
     * Maximum years of experience for doctors.
     * Value: 70 years
     */
    public static final int MAX_EXPERIENCE = 70;

    /**
     * Minimum length for name fields.
     * Value: 2 characters
     */
    public static final int MIN_NAME_LENGTH = 2;

    /**
     * Maximum length for name fields.
     * Value: 100 characters
     */
    public static final int MAX_NAME_LENGTH = 100;

    /**
     * Maximum length for medical notes and descriptions.
     * Value: 1000 characters
     */
    public static final int MAX_NOTES_LENGTH = 1000;

    // ==================== REGEX PATTERNS ====================

    /**
     * Regular expression pattern for validating contact numbers.
     * Matches exactly 10 digits.
     */
    public static final String CONTACT_PATTERN = "\\d{10}";

    /**
     * Regular expression pattern for validating email addresses.
     * Basic email format validation.
     */
    public static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";

    /**
     * Regular expression pattern for validating blood group.
     * Matches: A+, A-, B+, B-, AB+, AB-, O+, O-
     */
    public static final String BLOOD_GROUP_PATTERN = "^(A|B|AB|O)[+-]$";

    // ==================== FILE PATHS ====================

    /**
     * CSV file path for doctors data export.
     */
    public static final String DOCTORS_CSV = "doctors.csv";

    /**
     * CSV file path for patients data export.
     */
    public static final String PATIENTS_CSV = "patients.csv";

    /**
     * CSV file path for appointments data export.
     */
    public static final String APPOINTMENTS_CSV = "appointments.csv";

    /**
     * CSV file path for bills data export.
     */
    public static final String BILLS_CSV = "bills.csv";

    /**
     * Serialization file path for doctors data.
     */
    public static final String DOCTORS_SER = "doctors.ser";

    /**
     * Serialization file path for patients data.
     */
    public static final String PATIENTS_SER = "patients.ser";

    /**
     * Serialization file path for appointments data.
     */
    public static final String APPOINTMENTS_SER = "appointments.ser";

    /**
     * Serialization file path for bills data.
     */
    public static final String BILLS_SER = "bills.ser";

    /**
     * Directory path for backup files.
     */
    public static final String BACKUP_DIR = "backup";

    /**
     * Directory path for exported CSV files.
     */
    public static final String EXPORT_DIR = "exports";

    // ==================== CSV CONSTANTS ====================

    /**
     * Delimiter character for CSV files.
     * Value: comma (,)
     */
    public static final String CSV_DELIMITER = ",";

    /**
     * Quote character for CSV fields containing special characters.
     * Value: double quote (")
     */
    public static final String CSV_QUOTE = "\"";

    /**
     * Newline character for CSV files.
     * Value: system-dependent line separator
     */
    public static final String CSV_NEWLINE = System.lineSeparator();

    // ==================== DATE/TIME FORMAT CONSTANTS ====================

    /**
     * Date format pattern for displaying dates.
     * Format: yyyy-MM-dd (e.g., 2025-12-14)
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * Date-time format pattern for displaying timestamps.
     * Format: yyyy-MM-dd HH:mm (e.g., 2025-12-14 15:30)
     */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm";

    /**
     * Full date-time format pattern with seconds.
     * Format: yyyy-MM-dd HH:mm:ss (e.g., 2025-12-14 15:30:45)
     */
    public static final String DATETIME_FULL_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * Display format for bills and reports.
     * Format: dd/MM/yyyy (e.g., 14/12/2025)
     */
    public static final String BILL_DATE_FORMAT = "dd/MM/yyyy";

    // ==================== ID GENERATION CONSTANTS ====================

    /**
     * Prefix for doctor IDs.
     * Format: DOC-XXXXXX
     */
    public static final String DOCTOR_ID_PREFIX = "DOC-";

    /**
     * Prefix for patient IDs.
     * Format: PAT-XXXXXX
     */
    public static final String PATIENT_ID_PREFIX = "PAT-";

    /**
     * Prefix for appointment IDs.
     * Format: APPT-XXXXXX
     */
    public static final String APPOINTMENT_ID_PREFIX = "APPT-";

    /**
     * Prefix for bill IDs.
     * Format: BILL-XXXXXX
     */
    public static final String BILL_ID_PREFIX = "BILL-";

    /**
     * Prefix for medical condition IDs.
     * Format: COND-XXXXXX
     */
    public static final String CONDITION_ID_PREFIX = "COND-";

    /**
     * Number of digits in generated IDs (excluding prefix).
     * Value: 6 digits
     */
    public static final int ID_NUMBER_LENGTH = 6;

    // ==================== APPLICATION CONSTANTS ====================

    /**
     * Default server port for Spring Boot application.
     */
    public static final int DEFAULT_SERVER_PORT = 8080;

    /**
     * Application name.
     */
    public static final String APP_NAME = "MediTrack";

    /**
     * Application version.
     */
    public static final String APP_VERSION = "2.0";

    /**
     * Default pagination page size for large result sets.
     */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /**
     * Maximum number of appointments per doctor per day.
     */
    public static final int MAX_APPOINTMENTS_PER_DAY = 20;

    /**
     * Default appointment duration in minutes.
     */
    public static final int DEFAULT_APPOINTMENT_DURATION = 30;

    // ==================== VALIDATION MESSAGES ====================

    /**
     * Error message for null or empty fields.
     */
    public static final String ERROR_NULL_OR_EMPTY = "%s cannot be null or empty";

    /**
     * Error message for invalid email format.
     */
    public static final String ERROR_INVALID_EMAIL = "Invalid email format";

    /**
     * Error message for invalid contact number.
     */
    public static final String ERROR_INVALID_CONTACT =
        "Contact number must be exactly " + CONTACT_NUMBER_LENGTH + " digits";

    /**
     * Error message for invalid age range.
     */
    public static final String ERROR_INVALID_AGE =
        "Age must be between " + MIN_AGE + " and " + MAX_AGE;

    /**
     * Error message for invalid experience range.
     */
    public static final String ERROR_INVALID_EXPERIENCE =
        "Years of experience must be between " + MIN_EXPERIENCE + " and " + MAX_EXPERIENCE;

    /**
     * Error message for invalid consultation fee.
     */
    public static final String ERROR_INVALID_FEE =
        "Consultation fee must be between ₹" + MIN_CONSULTATION_FEE +
        " and ₹" + MAX_CONSULTATION_FEE;

    // ==================== SUCCESS MESSAGES ====================

    /**
     * Success message for doctor registration.
     */
    public static final String SUCCESS_DOCTOR_REGISTERED = "Doctor registered successfully";

    /**
     * Success message for patient registration.
     */
    public static final String SUCCESS_PATIENT_REGISTERED = "Patient registered successfully";

    /**
     * Success message for appointment scheduling.
     */
    public static final String SUCCESS_APPOINTMENT_SCHEDULED = "Appointment scheduled successfully";

    /**
     * Success message for bill generation.
     */
    public static final String SUCCESS_BILL_GENERATED = "Bill generated successfully";

    // ==================== BLOOD GROUP CONSTANTS ====================

    /**
     * Valid blood group types.
     */
    public static final String[] VALID_BLOOD_GROUPS = {
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    };

    // ==================== CURRENCY ====================

    /**
     * Currency symbol for India.
     */
    public static final String CURRENCY_SYMBOL = "₹";

    /**
     * Currency code for India.
     */
    public static final String CURRENCY_CODE = "INR";

    /**
     * Currency format pattern for amounts.
     * Format: ₹1,234.56
     */
    public static final String CURRENCY_FORMAT = CURRENCY_SYMBOL + "%,.2f";
}
