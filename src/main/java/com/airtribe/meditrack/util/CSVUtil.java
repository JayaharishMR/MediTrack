package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for CSV file operations in the MediTrack application.
 *
 * <p>This class provides methods for escaping, unescaping, and parsing CSV data,
 * ensuring proper handling of special characters, quotes, and delimiters.</p>
 *
 * <p><strong>Design Decision:</strong> Extracted from CsvDataHandler to provide
 * reusable CSV utilities following the Single Responsibility Principle.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public final class CSVUtil {

    /**
     * Private constructor to prevent instantiation.
     *
     * @throws AssertionError if instantiation is attempted
     */
    private CSVUtil() {
        throw new AssertionError("Utility class should not be instantiated");
    }

    // ==================== ESCAPING AND UNESCAPING ====================

    /**
     * Escapes a CSV field value for safe storage.
     *
     * <p>Rules:
     * <ul>
     *   <li>Null values become empty strings</li>
     *   <li>Fields containing delimiter, quotes, or newlines are enclosed in quotes</li>
     *   <li>Quote characters inside fields are doubled ("" instead of ")</li>
     * </ul>
     *
     * @param value the value to escape
     * @return escaped value safe for CSV storage
     */
    public static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        // Check if escaping is needed
        boolean needsEscaping = value.contains(Constants.CSV_DELIMITER) ||
                               value.contains(Constants.CSV_QUOTE) ||
                               value.contains("\n") ||
                               value.contains("\r");

        if (!needsEscaping) {
            return value;
        }

        // Escape quotes by doubling them
        String escaped = value.replace(Constants.CSV_QUOTE, Constants.CSV_QUOTE + Constants.CSV_QUOTE);

        // Wrap in quotes
        return Constants.CSV_QUOTE + escaped + Constants.CSV_QUOTE;
    }

    /**
     * Unescapes a CSV field value after reading.
     *
     * <p>Rules:
     * <ul>
     *   <li>Removes surrounding quotes if present</li>
     *   <li>Converts doubled quotes ("") back to single quotes (")</li>
     * </ul>
     *
     * @param value the value to unescape
     * @return unescaped value
     */
    public static String unescapeCsv(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // Remove surrounding quotes if present
        if (value.startsWith(Constants.CSV_QUOTE) && value.endsWith(Constants.CSV_QUOTE) &&
            value.length() >= 2) {
            value = value.substring(1, value.length() - 1);

            // Unescape doubled quotes
            value = value.replace(Constants.CSV_QUOTE + Constants.CSV_QUOTE, Constants.CSV_QUOTE);
        }

        return value;
    }

    // ==================== PARSING ====================

    /**
     * Parses a CSV line into individual fields, respecting quoted fields.
     *
     * <p>This method correctly handles:
     * <ul>
     *   <li>Fields enclosed in quotes</li>
     *   <li>Delimiters within quoted fields</li>
     *   <li>Escaped quotes within quoted fields</li>
     *   <li>Empty fields</li>
     * </ul>
     *
     * @param line the CSV line to parse
     * @return array of field values
     */
    public static String[] parseCsvLine(String line) {
        if (line == null || line.isEmpty()) {
            return new String[0];
        }

        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;

        while (i < line.length()) {
            char c = line.charAt(i);

            if (c == '"') {
                // Check if it's an escaped quote (doubled quote)
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // It's an escaped quote, add single quote to field
                    currentField.append('"');
                    i += 2; // Skip both quotes
                } else {
                    // Toggle quote mode
                    inQuotes = !inQuotes;
                    i++;
                }
            } else if (c == ',' && !inQuotes) {
                // End of field
                fields.add(currentField.toString());
                currentField = new StringBuilder();
                i++;
            } else {
                // Regular character
                currentField.append(c);
                i++;
            }
        }

        // Add the last field
        fields.add(currentField.toString());

        return fields.toArray(new String[0]);
    }

    /**
     * Alternative parsing method that splits by delimiter and unescapes each field.
     * Simpler but less accurate for complex CSV data.
     *
     * @param line the CSV line to parse
     * @return array of unescaped field values
     * @deprecated Use {@link #parseCsvLine(String)} for better handling of quoted fields
     */
    @Deprecated
    public static String[] parseCsvLineSimple(String line) {
        if (line == null || line.isEmpty()) {
            return new String[0];
        }

        String[] fields = line.split(Constants.CSV_DELIMITER, -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = unescapeCsv(fields[i]);
        }

        return fields;
    }

    // ==================== JOINING ====================

    /**
     * Joins multiple fields into a single CSV line, escaping as needed.
     *
     * @param fields the fields to join
     * @return CSV line with properly escaped fields
     */
    public static String joinCsvFields(String... fields) {
        if (fields == null || fields.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(Constants.CSV_DELIMITER);
            }
            sb.append(escapeCsv(fields[i]));
        }

        return sb.toString();
    }

    /**
     * Joins a list of fields into a single CSV line, escaping as needed.
     *
     * @param fields the list of fields to join
     * @return CSV line with properly escaped fields
     */
    public static String joinCsvFields(List<String> fields) {
        if (fields == null || fields.isEmpty()) {
            return "";
        }

        return joinCsvFields(fields.toArray(new String[0]));
    }

    // ==================== VALIDATION ====================

    /**
     * Checks if a string is a valid CSV line (basic validation).
     *
     * @param line the line to validate
     * @return true if the line appears to be valid CSV
     */
    public static boolean isValidCsvLine(String line) {
        if (line == null) {
            return false;
        }

        // Check for unclosed quotes
        int quoteCount = 0;
        boolean escaped = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (escaped) {
                    escaped = false; // This was an escaped quote
                } else {
                    quoteCount++;
                    // Check if next char is also a quote (escaped)
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        escaped = true;
                    }
                }
            }
        }

        // Quote count should be even (each opening quote has a closing quote)
        return quoteCount % 2 == 0;
    }

    /**
     * Counts the number of fields in a CSV line.
     *
     * @param line the CSV line
     * @return number of fields
     */
    public static int countFields(String line) {
        if (line == null || line.isEmpty()) {
            return 0;
        }

        return parseCsvLine(line).length;
    }

    // ==================== CONVERSION HELPERS ====================

    /**
     * Converts a boolean value to CSV-safe string.
     *
     * @param value the boolean value
     * @return "true" or "false"
     */
    public static String booleanToCsv(boolean value) {
        return String.valueOf(value);
    }

    /**
     * Converts a CSV string to boolean.
     *
     * @param value the CSV string
     * @return true if value equals "true" (case-insensitive), false otherwise
     */
    public static boolean csvToBoolean(String value) {
        return value != null && value.trim().equalsIgnoreCase("true");
    }

    /**
     * Converts an integer to CSV-safe string.
     *
     * @param value the integer value
     * @return string representation
     */
    public static String intToCsv(int value) {
        return String.valueOf(value);
    }

    /**
     * Converts a CSV string to integer.
     *
     * @param value the CSV string
     * @return parsed integer, or 0 if invalid
     */
    public static int csvToInt(String value) {
        try {
            return value != null ? Integer.parseInt(value.trim()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Converts a CSV string to integer with default value.
     *
     * @param value the CSV string
     * @param defaultValue value to return if parsing fails
     * @return parsed integer, or defaultValue if invalid
     */
    public static int csvToInt(String value, int defaultValue) {
        try {
            return value != null ? Integer.parseInt(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Converts a double to CSV-safe string.
     *
     * @param value the double value
     * @return string representation
     */
    public static String doubleToCsv(double value) {
        return String.valueOf(value);
    }

    /**
     * Converts a CSV string to double.
     *
     * @param value the CSV string
     * @return parsed double, or 0.0 if invalid
     */
    public static double csvToDouble(String value) {
        try {
            return value != null ? Double.parseDouble(value.trim()) : 0.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Converts a CSV string to double with default value.
     *
     * @param value the CSV string
     * @param defaultValue value to return if parsing fails
     * @return parsed double, or defaultValue if invalid
     */
    public static double csvToDouble(String value, double defaultValue) {
        try {
            return value != null ? Double.parseDouble(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // ==================== HEADER GENERATION ====================

    /**
     * Creates a CSV header line from column names.
     *
     * @param columnNames the column names
     * @return CSV header line
     */
    public static String createHeader(String... columnNames) {
        return joinCsvFields(columnNames);
    }

    /**
     * Checks if a line is likely a CSV header (heuristic check).
     *
     * @param line the line to check
     * @return true if line appears to be a header
     */
    public static boolean looksLikeHeader(String line) {
        if (line == null || line.trim().isEmpty()) {
            return false;
        }

        // Headers typically don't start with numbers and contain descriptive text
        String[] fields = parseCsvLine(line);

        if (fields.length == 0) {
            return false;
        }

        // Check first field doesn't start with a digit (most data rows start with IDs)
        String firstField = fields[0].trim();
        return !firstField.isEmpty() && !Character.isDigit(firstField.charAt(0));
    }
}
