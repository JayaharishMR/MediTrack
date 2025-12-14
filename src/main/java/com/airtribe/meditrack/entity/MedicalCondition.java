package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Represents a medical condition in a patient's medical history.
 * This class provides structured storage for medical conditions with validation.
 *
 * Features:
 * - Immutable design with final fields
 * - Validation at construction time
 * - Serializable for persistence
 * - Cloneable for deep copying
 *
 */
public class MedicalCondition implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * Valid severity levels for medical conditions.
     */
    private static final List<String> VALID_SEVERITIES = Arrays.asList("MILD", "MODERATE", "SEVERE");

    /**
     * Unique identifier for this medical condition.
     */
    private final String conditionId;

    /**
     * Date when the condition was diagnosed.
     */
    private final LocalDate diagnosisDate;

    /**
     * Name of the medical condition (e.g., "Hypertension", "Diabetes").
     */
    private final String conditionName;

    /**
     * Severity level: MILD, MODERATE, or SEVERE.
     */
    private final String severity;

    /**
     * Current treatment plan for the condition.
     */
    private final String treatment;

    /**
     * Additional notes about the condition.
     */
    private final String notes;

    /**
     * Constructs a new MedicalCondition with validation.
     *
     * @param conditionName the name of the condition (cannot be null or empty)
     * @param diagnosisDate the date of diagnosis (cannot be null or in the future)
     * @param severity the severity level (MILD, MODERATE, or SEVERE)
     * @param treatment the treatment plan (defaults to "Not specified" if null)
     * @param notes additional notes (defaults to empty string if null)
     * @throws InvalidDataException if any validation fails
     */
    public MedicalCondition(String conditionName, LocalDate diagnosisDate,
                           String severity, String treatment, String notes) {
        this.conditionId = IdGenerator.getInstance().generateConditionId();
        this.diagnosisDate = validateDate(diagnosisDate);
        this.conditionName = validateConditionName(conditionName);
        this.severity = validateSeverity(severity);
        this.treatment = treatment != null ? treatment.trim() : "Not specified";
        this.notes = notes != null ? notes.trim() : "";
    }

    /**
     * Validates the diagnosis date.
     *
     * @param date the date to validate
     * @return the validated date
     * @throws InvalidDataException if date is null or in the future
     */
    private LocalDate validateDate(LocalDate date) {
        if (date == null) {
            throw new InvalidDataException("Diagnosis date cannot be null");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new InvalidDataException("Diagnosis date cannot be in the future");
        }
        return date;
    }

    /**
     * Validates the condition name.
     *
     * @param name the name to validate
     * @return the validated and trimmed name
     * @throws InvalidDataException if name is null or empty
     */
    private String validateConditionName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Condition name cannot be empty");
        }
        return name.trim();
    }

    /**
     * Validates the severity level.
     *
     * @param severity the severity to validate
     * @return the validated severity in uppercase
     * @throws InvalidDataException if severity is invalid
     */
    private String validateSeverity(String severity) {
        if (severity == null) {
            return "MODERATE"; // Default severity
        }

        String upperSeverity = severity.toUpperCase().trim();
        if (!VALID_SEVERITIES.contains(upperSeverity)) {
            throw new InvalidDataException(
                "Invalid severity level: " + severity +
                ". Must be one of: " + VALID_SEVERITIES
            );
        }
        return upperSeverity;
    }

    /**
     * Creates a deep copy of this MedicalCondition.
     * Since all fields are immutable (final and immutable types), shallow clone is sufficient.
     *
     * @return a clone of this object
     */
    @Override
    public MedicalCondition clone() {
        try {
            return (MedicalCondition) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable not supported", e);
        }
    }

    // Getters only - no setters (immutable design)

    public String getConditionId() {
        return conditionId;
    }

    public LocalDate getDiagnosisDate() {
        return diagnosisDate;
    }

    public String getConditionName() {
        return conditionName;
    }

    public String getSeverity() {
        return severity;
    }

    public String getTreatment() {
        return treatment;
    }

    public String getNotes() {
        return notes;
    }

    /**
     * Checks equality based on conditionId.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MedicalCondition that = (MedicalCondition) o;
        return Objects.equals(conditionId, that.conditionId);
    }

    /**
     * Returns the hash code based on conditionId.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(conditionId);
    }

    /**
     * Returns a string representation of this medical condition.
     *
     * @return a formatted string with all condition details
     */
    @Override
    public String toString() {
        return "MedicalCondition{" +
                "conditionId='" + conditionId + '\'' +
                ", diagnosisDate=" + diagnosisDate +
                ", conditionName='" + conditionName + '\'' +
                ", severity='" + severity + '\'' +
                ", treatment='" + treatment + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}
