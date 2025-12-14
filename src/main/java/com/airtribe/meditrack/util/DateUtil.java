package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations in the MediTrack application.
 *
 * <p>This class provides standardized date/time formatting, parsing, and manipulation
 * methods, ensuring consistency across the application.</p>
 *
 * <p><strong>Design Decision:</strong> Uses pre-compiled DateTimeFormatter instances
 * for better performance and thread safety.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public final class DateUtil {

    // Pre-compiled formatters for performance (DateTimeFormatter is thread-safe)
    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);

    private static final DateTimeFormatter DATETIME_FORMATTER =
        DateTimeFormatter.ofPattern(Constants.DATETIME_FORMAT);

    private static final DateTimeFormatter DATETIME_FULL_FORMATTER =
        DateTimeFormatter.ofPattern(Constants.DATETIME_FULL_FORMAT);

    private static final DateTimeFormatter BILL_DATE_FORMATTER =
        DateTimeFormatter.ofPattern(Constants.BILL_DATE_FORMAT);

    /**
     * Private constructor to prevent instantiation.
     *
     * @throws AssertionError if instantiation is attempted
     */
    private DateUtil() {
        throw new AssertionError("Utility class should not be instantiated");
    }

    // ==================== FORMATTING METHODS ====================

    /**
     * Formats a LocalDate to standard format (yyyy-MM-dd).
     *
     * @param date the date to format
     * @return formatted date string, or empty string if date is null
     */
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    /**
     * Formats a LocalDateTime to standard format (yyyy-MM-dd HH:mm).
     *
     * @param dateTime the date-time to format
     * @return formatted date-time string, or empty string if dateTime is null
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "";
    }

    /**
     * Formats a LocalDateTime to full format with seconds (yyyy-MM-dd HH:mm:ss).
     *
     * @param dateTime the date-time to format
     * @return formatted date-time string, or empty string if dateTime is null
     */
    public static String formatDateTimeFull(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FULL_FORMATTER) : "";
    }

    /**
     * Formats a LocalDate for bills and reports (dd/MM/yyyy).
     *
     * @param date the date to format
     * @return formatted date string, or empty string if date is null
     */
    public static String formatBillDate(LocalDate date) {
        return date != null ? date.format(BILL_DATE_FORMATTER) : "";
    }

    /**
     * Formats a LocalDateTime for bills using the bill date format.
     *
     * @param dateTime the date-time to format
     * @return formatted date string (date part only), or empty string if dateTime is null
     */
    public static String formatBillDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalDate().format(BILL_DATE_FORMATTER) : "";
    }

    // ==================== PARSING METHODS ====================

    /**
     * Parses a date string in standard format (yyyy-MM-dd).
     *
     * @param dateStr the date string to parse
     * @return the parsed LocalDate
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDate parseDate(String dateStr) throws DateTimeParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new DateTimeParseException("Date string cannot be null or empty", "", 0);
        }
        return LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
    }

    /**
     * Parses a date-time string in standard format (yyyy-MM-dd HH:mm).
     *
     * @param dateTimeStr the date-time string to parse
     * @return the parsed LocalDateTime
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            throw new DateTimeParseException("DateTime string cannot be null or empty", "", 0);
        }
        return LocalDateTime.parse(dateTimeStr.trim(), DATETIME_FORMATTER);
    }

    /**
     * Parses a date-time string in full format (yyyy-MM-dd HH:mm:ss).
     *
     * @param dateTimeStr the date-time string to parse
     * @return the parsed LocalDateTime
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDateTime parseDateTimeFull(String dateTimeStr) throws DateTimeParseException {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            throw new DateTimeParseException("DateTime string cannot be null or empty", "", 0);
        }
        return LocalDateTime.parse(dateTimeStr.trim(), DATETIME_FULL_FORMATTER);
    }

    /**
     * Parses a date string in bill format (dd/MM/yyyy).
     *
     * @param dateStr the date string to parse
     * @return the parsed LocalDate
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDate parseBillDate(String dateStr) throws DateTimeParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new DateTimeParseException("Date string cannot be null or empty", "", 0);
        }
        return LocalDate.parse(dateStr.trim(), BILL_DATE_FORMATTER);
    }

    // ==================== DATE COMPARISON METHODS ====================

    /**
     * Checks if a date-time is in the future (after current time).
     *
     * @param dateTime the date-time to check
     * @return true if dateTime is in the future, false otherwise (including if null)
     */
    public static boolean isFutureDate(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    /**
     * Checks if a date is in the past (before current date).
     *
     * @param date the date to check
     * @return true if date is in the past, false otherwise (including if null)
     */
    public static boolean isPastDate(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }

    /**
     * Checks if a date is today.
     *
     * @param date the date to check
     * @return true if date is today, false otherwise (including if null)
     */
    public static boolean isToday(LocalDate date) {
        return date != null && date.equals(LocalDate.now());
    }

    /**
     * Checks if a date-time is today.
     *
     * @param dateTime the date-time to check
     * @return true if dateTime is today, false otherwise (including if null)
     */
    public static boolean isToday(LocalDateTime dateTime) {
        return dateTime != null && dateTime.toLocalDate().equals(LocalDate.now());
    }

    /**
     * Checks if two dates are on the same day.
     *
     * @param date1 first date
     * @param date2 second date
     * @return true if both dates are non-null and on the same day
     */
    public static boolean isSameDay(LocalDate date1, LocalDate date2) {
        return date1 != null && date2 != null && date1.equals(date2);
    }

    /**
     * Checks if two date-times are on the same day.
     *
     * @param dateTime1 first date-time
     * @param dateTime2 second date-time
     * @return true if both date-times are non-null and on the same day
     */
    public static boolean isSameDay(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        return dateTime1 != null && dateTime2 != null &&
               dateTime1.toLocalDate().equals(dateTime2.toLocalDate());
    }

    // ==================== DATE CALCULATION METHODS ====================

    /**
     * Calculates the number of days between two dates.
     *
     * @param startDate the start date
     * @param endDate the end date
     * @return number of days between dates (negative if endDate is before startDate)
     * @throws IllegalArgumentException if either date is null
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * Calculates the number of years between two dates (age calculation).
     *
     * @param birthDate the birth date
     * @param currentDate the current date (or date to calculate age at)
     * @return number of complete years
     * @throws IllegalArgumentException if either date is null
     */
    public static long yearsBetween(LocalDate birthDate, LocalDate currentDate) {
        if (birthDate == null || currentDate == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }
        return ChronoUnit.YEARS.between(birthDate, currentDate);
    }

    /**
     * Calculates age from birth date to current date.
     *
     * @param birthDate the birth date
     * @return age in years
     * @throws IllegalArgumentException if birthDate is null
     */
    public static long calculateAge(LocalDate birthDate) {
        return yearsBetween(birthDate, LocalDate.now());
    }

    /**
     * Adds days to a date.
     *
     * @param date the starting date
     * @param daysToAdd number of days to add (can be negative to subtract)
     * @return new date with days added
     * @throws IllegalArgumentException if date is null
     */
    public static LocalDate addDays(LocalDate date, long daysToAdd) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        return date.plusDays(daysToAdd);
    }

    /**
     * Adds hours to a date-time.
     *
     * @param dateTime the starting date-time
     * @param hoursToAdd number of hours to add (can be negative to subtract)
     * @return new date-time with hours added
     * @throws IllegalArgumentException if dateTime is null
     */
    public static LocalDateTime addHours(LocalDateTime dateTime, long hoursToAdd) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        return dateTime.plusHours(hoursToAdd);
    }

    /**
     * Adds minutes to a date-time.
     *
     * @param dateTime the starting date-time
     * @param minutesToAdd number of minutes to add (can be negative to subtract)
     * @return new date-time with minutes added
     * @throws IllegalArgumentException if dateTime is null
     */
    public static LocalDateTime addMinutes(LocalDateTime dateTime, long minutesToAdd) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        return dateTime.plusMinutes(minutesToAdd);
    }

    // ==================== CONVENIENCE METHODS ====================

    /**
     * Gets the current date.
     *
     * @return current LocalDate
     */
    public static LocalDate getCurrentDate() {
        return LocalDate.now();
    }

    /**
     * Gets the current date-time.
     *
     * @return current LocalDateTime
     */
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    /**
     * Gets the current date-time formatted as a string.
     *
     * @return formatted current date-time
     */
    public static String getCurrentDateTimeString() {
        return formatDateTime(LocalDateTime.now());
    }

    /**
     * Gets the start of today (00:00:00).
     *
     * @return LocalDateTime representing today at midnight
     */
    public static LocalDateTime getStartOfToday() {
        return LocalDate.now().atStartOfDay();
    }

    /**
     * Gets the end of today (23:59:59).
     *
     * @return LocalDateTime representing today at 23:59:59
     */
    public static LocalDateTime getEndOfToday() {
        return LocalDate.now().atTime(23, 59, 59);
    }

    /**
     * Checks if a date-time falls within a date range (inclusive).
     *
     * @param dateTime the date-time to check
     * @param startDate start of range
     * @param endDate end of range
     * @return true if dateTime is within the range
     * @throws IllegalArgumentException if any parameter is null
     */
    public static boolean isWithinRange(LocalDateTime dateTime, LocalDate startDate, LocalDate endDate) {
        if (dateTime == null || startDate == null || endDate == null) {
            throw new IllegalArgumentException("Parameters cannot be null");
        }

        LocalDate checkDate = dateTime.toLocalDate();
        return !checkDate.isBefore(startDate) && !checkDate.isAfter(endDate);
    }

    /**
     * Checks if a date-time falls within a date-time range (inclusive).
     *
     * @param dateTime the date-time to check
     * @param start start of range
     * @param end end of range
     * @return true if dateTime is within the range
     * @throws IllegalArgumentException if any parameter is null
     */
    public static boolean isWithinRange(LocalDateTime dateTime, LocalDateTime start, LocalDateTime end) {
        if (dateTime == null || start == null || end == null) {
            throw new IllegalArgumentException("Parameters cannot be null");
        }

        return !dateTime.isBefore(start) && !dateTime.isAfter(end);
    }

    // ==================== ISO FORMAT SUPPORT ====================

    /**
     * Parses an ISO date-time string (with 'T' separator).
     *
     * @param isoDateTimeStr ISO format date-time string
     * @return parsed LocalDateTime
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDateTime parseIsoDateTime(String isoDateTimeStr) throws DateTimeParseException {
        if (isoDateTimeStr == null || isoDateTimeStr.trim().isEmpty()) {
            throw new DateTimeParseException("ISO DateTime string cannot be null or empty", "", 0);
        }
        return LocalDateTime.parse(isoDateTimeStr.trim());
    }

    /**
     * Formats a LocalDateTime to ISO format (with 'T' separator).
     *
     * @param dateTime the date-time to format
     * @return ISO formatted string, or empty string if dateTime is null
     */
    public static String formatIsoDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toString() : "";
    }
}
