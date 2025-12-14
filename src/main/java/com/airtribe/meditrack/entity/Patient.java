package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a Patient in the MediTrack system.
 *
 * <p>This class extends Person to inherit common person attributes (name, contact, email)
 * and adds patient-specific attributes (age, blood group, medical history).</p>
 *
 * <p><strong>Version 2.0 Changes:</strong></p>
 * <ul>
 *   <li>Now extends Person abstract class (eliminates code duplication)</li>
 *   <li>Uses centralized Validator for validation</li>
 *   <li>Implements Searchable interface (via Person)</li>
 *   <li>Maintains deep copy semantics for medical history</li>
 * </ul>
 *
 * <p><strong>Features:</strong></p>
 * <ul>
 *   <li>Immutable ID (final patientId from Person)</li>
 *   <li>Structured medical history (List&lt;MedicalCondition&gt;)</li>
 *   <li>Deep copy cloning for all medical conditions</li>
 *   <li>Defensive copying to protect internal state</li>
 *   <li>Comprehensive validation</li>
 *   <li>Searchable for query operations</li>
 * </ul>
 *
 * @author MediTrack Team
 * @version 2.0
 * @see Person
 * @see MedicalCondition
 */
public class Patient extends Person {

    private static final long serialVersionUID = 1L;

    /**
     * Patient's age (0-150 years).
     */
    private int age;

    /**
     * Patient's blood group (A+, A-, B+, B-, AB+, AB-, O+, O-, UNKNOWN).
     */
    private String bloodGroup;

    /**
     * Structured medical history - list of medical conditions.
     * This is the critical field that requires deep copying.
     */
    private List<MedicalCondition> medicalHistory;

    // ==================== CONSTRUCTORS ====================

    /**
     * Constructs a new Patient with validation.
     *
     * @param name the patient's name
     * @param age the patient's age (0-150)
     * @param contactNumber the contact number (must be 10 digits)
     * @param email the email address
     * @param bloodGroup the blood group (A+, A-, B+, B-, AB+, AB-, O+, O-, UNKNOWN)
     * @throws InvalidDataException if any validation fails
     */
    public Patient(String name, int age, String contactNumber,
                   String email, String bloodGroup) {
        // Call Person constructor for common fields
        super(IdGenerator.getInstance().generatePatientId(), name, contactNumber, email);

        // Validate and set patient-specific fields
        this.age = Validator.validateAge(age);
        this.bloodGroup = Validator.validateBloodGroup(bloodGroup);
        this.medicalHistory = new ArrayList<>();
    }

    // ==================== CLONING (DEEP COPY) ====================

    /**
     * Creates a deep copy of this Patient.
     *
     * <p><strong>CRITICAL METHOD:</strong> Demonstrates deep copy semantics.</p>
     *
     * <p>Deep copy strategy:</p>
     * <ol>
     *   <li>Clone the Patient object itself (shallow copy of primitives/immutables from Person)</li>
     *   <li>Create a new ArrayList for medicalHistory</li>
     *   <li>Clone each MedicalCondition and add to the new list</li>
     * </ol>
     *
     * <p><strong>Result:</strong> Modifying the clone's medical history does NOT affect the original!</p>
     *
     * @return a deep copy of this patient
     */
    @Override
    public Patient clone() {
        // Step 1: Shallow clone the Patient object (uses Person.shallowClone())
        Patient cloned = (Patient) shallowClone();

        // Step 2: Create new ArrayList for medical history
        cloned.medicalHistory = new ArrayList<>();

        // Step 3: Deep copy each MedicalCondition
        for (MedicalCondition condition : this.medicalHistory) {
            cloned.medicalHistory.add(condition.clone());
        }

        return cloned;
    }

    // ==================== MEDICAL HISTORY MANAGEMENT ====================

    /**
     * Adds a medical condition to this patient's history.
     *
     * @param condition the medical condition to add (cannot be null)
     * @throws InvalidDataException if condition is null
     */
    public void addMedicalCondition(MedicalCondition condition) {
        if (condition == null) {
            throw new InvalidDataException("Medical condition cannot be null");
        }
        this.medicalHistory.add(condition);
    }

    /**
     * Removes a medical condition from this patient's history.
     *
     * @param condition the medical condition to remove
     * @return true if the condition was removed, false if not found
     */
    public boolean removeMedicalCondition(MedicalCondition condition) {
        return this.medicalHistory.remove(condition);
    }

    /**
     * Returns an unmodifiable view of the medical history.
     *
     * <p>This is defensive programming - prevents external code from modifying the internal list.</p>
     *
     * @return an unmodifiable list of medical conditions
     */
    public List<MedicalCondition> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    /**
     * Returns a deep copy of the medical history list.
     *
     * <p>Each MedicalCondition in the returned list is a clone.</p>
     *
     * @return a new list with cloned medical conditions
     */
    public List<MedicalCondition> getMedicalHistoryDeepCopy() {
        return medicalHistory.stream()
            .map(MedicalCondition::clone)
            .collect(Collectors.toList());
    }

    /**
     * Gets the count of medical conditions in history.
     *
     * @return number of medical conditions
     */
    public int getMedicalHistoryCount() {
        return medicalHistory.size();
    }

    /**
     * Checks if patient has any medical conditions in history.
     *
     * @return true if medical history is not empty
     */
    public boolean hasMedicalHistory() {
        return !medicalHistory.isEmpty();
    }

    /**
     * Checks if patient has a specific condition by name.
     *
     * @param conditionName the name of the condition to search for
     * @return true if patient has this condition
     */
    public boolean hasCondition(String conditionName) {
        if (conditionName == null || conditionName.trim().isEmpty()) {
            return false;
        }

        String searchTerm = conditionName.toLowerCase();
        return medicalHistory.stream()
            .anyMatch(condition -> condition.getConditionName()
                    .toLowerCase()
                    .contains(searchTerm));
    }

    /**
     * Gets all medical conditions with a specific severity level.
     *
     * @param severity the severity level to filter by
     * @return list of conditions with matching severity
     */
    public List<MedicalCondition> getConditionsBySeverity(String severity) {
        return medicalHistory.stream()
            .filter(condition -> condition.getSeverity().equalsIgnoreCase(severity))
            .collect(Collectors.toList());
    }

    /**
     * Clears all medical history.
     *
     * <p><strong>Warning:</strong> Use with caution! This permanently removes all medical history.</p>
     */
    public void clearMedicalHistory() {
        this.medicalHistory.clear();
    }

    // ==================== GETTERS ====================

    /**
     * Gets the patient ID.
     *
     * <p>Convenience method that delegates to Person.getId().</p>
     *
     * @return the patient ID
     */
    public String getPatientId() {
        return id; // Inherited protected field from Person
    }

    /**
     * Gets the patient's age.
     *
     * @return age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Gets the patient's blood group.
     *
     * @return blood group (e.g., "A+", "O-")
     */
    public String getBloodGroup() {
        return bloodGroup;
    }

    // ==================== SETTERS ====================

    /**
     * Sets the patient's age.
     *
     * @param age the age (0-150)
     * @throws InvalidDataException if age is out of range
     */
    public void setAge(int age) {
        this.age = Validator.validateAge(age);
    }

    /**
     * Sets the patient's blood group.
     *
     * @param bloodGroup the blood group
     * @throws InvalidDataException if blood group is invalid
     */
    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = Validator.validateBloodGroup(bloodGroup);
    }

    // ==================== OBJECT METHODS ====================

    /**
     * Checks equality based on patientId.
     *
     * <p>Delegates to Person.equals() which compares based on ID.</p>
     *
     * @param o the object to compare with
     * @return true if the objects have the same ID, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    /**
     * Returns the hash code based on patientId.
     *
     * <p>Delegates to Person.hashCode() which hashes based on ID.</p>
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * Returns a string representation of this patient.
     *
     * @return a formatted string with all patient details
     */
    @Override
    public String toString() {
        return "Patient{" +
                "patientId='" + id + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", contactNumber='" + contactNumber + '\'' +
                ", email='" + email + '\'' +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", medicalHistoryCount=" + medicalHistory.size() +
                '}';
    }

    // ==================== BUSINESS LOGIC ====================

    /**
     * Checks if patient is a minor (under 18 years old).
     *
     * @return true if age is less than 18
     */
    public boolean isMinor() {
        return age < 18;
    }

    /**
     * Checks if patient is a senior (65 years or older).
     *
     * @return true if age is 65 or more
     */
    public boolean isSenior() {
        return age >= 65;
    }

    /**
     * Checks if patient is a pediatric case (under 12 years old).
     *
     * @return true if age is less than 12
     */
    public boolean isPediatric() {
        return age < 12;
    }

    /**
     * Gets a summary of the patient's medical history.
     *
     * @return formatted string with condition names
     */
    public String getMedicalHistorySummary() {
        if (medicalHistory.isEmpty()) {
            return "No medical history recorded";
        }

        return medicalHistory.stream()
            .map(MedicalCondition::getConditionName)
            .collect(Collectors.joining(", "));
    }

    /**
     * Checks if blood type is compatible for donation with another blood type.
     *
     * <p>Basic compatibility check (simplified):</p>
     * <ul>
     *   <li>O- can donate to all</li>
     *   <li>AB+ can receive from all</li>
     *   <li>Same blood group is always compatible</li>
     * </ul>
     *
     * @param recipientBloodGroup the recipient's blood group
     * @return true if donation is potentially compatible
     */
    public boolean canDonateTo(String recipientBloodGroup) {
        if (bloodGroup.equals("O-")) {
            return true; // Universal donor
        }
        if (recipientBloodGroup.equals("AB+")) {
            return true; // Universal recipient
        }
        return bloodGroup.equals(recipientBloodGroup);
    }
}
