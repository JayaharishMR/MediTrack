package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.enums.Severity;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a medical condition in a patient's medical history.
 *
 * <p><strong>Version 2.0 Changes:</strong></p>
 * <ul>
 *   <li>Now uses Severity enum instead of String (type-safe)</li>
 *   <li>Maintains backward compatibility with String-based constructor</li>
 *   <li>Immutable design with final fields</li>
 *   <li>Validation at construction time</li>
 *   <li>Serializable for persistence</li>
 *   <li>Cloneable for deep copying</li>
 * </ul>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public class MedicalCondition implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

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
     * Severity level using type-safe enum.
     * Possible values: MILD, MODERATE, SEVERE, CRITICAL
     */
    private final Severity severity;

    /**
     * Current treatment plan for the condition.
     */
    private final String treatment;

    /**
     * Additional notes about the condition.
     */
    private final String notes;

    /**
     * Constructs a new MedicalCondition with enum-based severity (primary constructor).
     *
     * @param conditionName the name of the condition (cannot be null or empty)
     * @param diagnosisDate the date of diagnosis (cannot be null or in the future)
     * @param severity the severity level enum (defaults to MODERATE if null)
     * @param treatment the treatment plan (defaults to "Not specified" if null)
     * @param notes additional notes (defaults to empty string if null)
     * @throws InvalidDataException if any validation fails
     */
    public MedicalCondition(String conditionName, LocalDate diagnosisDate,
                           Severity severity, String treatment, String notes) {
        this.conditionId = IdGenerator.getInstance().generateConditionId();
        this.diagnosisDate = validateDate(diagnosisDate);
        this.conditionName = validateConditionName(conditionName);
        this.severity = severity != null ? severity : Severity.MODERATE;
        this.treatment = treatment != null ? treatment.trim() : "Not specified";
        this.notes = notes != null ? notes.trim() : "";
    }

    /**
     * Constructs a new MedicalCondition with string-based severity (backward compatibility).
     *
     * @param conditionName the name of the condition (cannot be null or empty)
     * @param diagnosisDate the date of diagnosis (cannot be null or in the future)
     * @param severity the severity level as string (e.g., "Mild", "Moderate")
     * @param treatment the treatment plan (defaults to "Not specified" if null)
     * @param notes additional notes (defaults to empty string if null)
     * @throws InvalidDataException if any validation fails
     */
    public MedicalCondition(String conditionName, LocalDate diagnosisDate,
                           String severity, String treatment, String notes) {
        this(conditionName, diagnosisDate,
             severity != null ? Severity.fromString(severity) : Severity.MODERATE,
             treatment, notes);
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

    /**
     * Gets the severity enum.
     *
     * @return the severity enum
     */
    public Severity getSeverityEnum() {
        return severity;
    }

    /**
     * Gets the severity as string (for backward compatibility).
     *
     * @return the severity display name
     */
    public String getSeverity() {
        return severity.getDisplayName();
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
