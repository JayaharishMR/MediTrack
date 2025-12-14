package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Represents a Patient in the MediTrack system.
 *
 * Features:
 * - Immutable ID (final patientId)
 * - Structured medical history (List<MedicalCondition>)
 * - Deep copy cloning for all medical conditions
 * - Defensive copying to protect internal state
 * - Comprehensive validation
 *
 */
public class Patient implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * Valid blood group types.
     */
    private static final List<String> VALID_BLOOD_GROUPS = Arrays.asList(
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "UNKNOWN"
    );

    /**
     * Unique, immutable identifier for this patient.
     */
    private final String patientId;

    /**
     * Patient's full name.
     */
    private String name;

    /**
     * Patient's age.
     */
    private int age;

    /**
     * Patient's contact number (must be 10 digits).
     */
    private String contactNumber;

    /**
     * Patient's email address.
     */
    private String email;

    /**
     * Patient's blood group.
     */
    private String bloodGroup;

    /**
     * Structured medical history - list of medical conditions.
     * This is the critical field that requires deep copying.
     */
    private List<MedicalCondition> medicalHistory;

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
        this.patientId = IdGenerator.getInstance().generatePatientId();
        this.name = validateName(name);
        this.age = validateAge(age);
        this.contactNumber = validateContact(contactNumber);
        this.email = validateEmail(email);
        this.bloodGroup = validateBloodGroup(bloodGroup);
        this.medicalHistory = new ArrayList<>();
    }

    /**
     * Validates the patient's name.
     *
     * @param name the name to validate
     * @return the validated and trimmed name
     * @throws InvalidDataException if name is null or empty
     */
    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Patient name cannot be empty");
        }
        return name.trim();
    }

    /**
     * Validates the patient's age (must be between 0 and 150).
     *
     * @param age the age to validate
     * @return the validated age
     * @throws InvalidDataException if age is out of range
     */
    private int validateAge(int age) {
        if (age < 0 || age > 150) {
            throw new InvalidDataException("Invalid age: " + age + ". Must be between 0 and 150.");
        }
        return age;
    }

    /**
     * Validates the contact number (must be exactly 10 digits).
     *
     * @param contact the contact number to validate
     * @return the validated contact number
     * @throws InvalidDataException if contact is invalid
     */
    private String validateContact(String contact) {
        if (contact == null || !contact.matches("\\d{10}")) {
            throw new InvalidDataException("Contact number must be exactly 10 digits");
        }
        return contact;
    }

    /**
     * Validates the email address format.
     *
     * @param email the email to validate
     * @return the validated email
     * @throws InvalidDataException if email format is invalid
     */
    private String validateEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new InvalidDataException("Invalid email format");
        }
        return email.trim();
    }

    /**
     * Validates the blood group.
     *
     * @param bloodGroup the blood group to validate
     * @return the validated blood group
     * @throws InvalidDataException if blood group is invalid
     */
    private String validateBloodGroup(String bloodGroup) {
        if (bloodGroup == null) {
            return "UNKNOWN";
        }

        String upper = bloodGroup.toUpperCase().trim();
        if (!VALID_BLOOD_GROUPS.contains(upper)) {
            throw new InvalidDataException(
                "Invalid blood group: " + bloodGroup +
                ". Must be one of: " + VALID_BLOOD_GROUPS
            );
        }
        return upper;
    }

    /**
     * Creates a deep copy of this Patient.
     * This is a CRITICAL method demonstrating deep copy semantics.
     *
     * Deep copy strategy:
     * 1. Clone the Patient object itself (shallow copy of primitives/immutables)
     * 2. Create a new ArrayList for medicalHistory
     * 3. Clone each MedicalCondition and add to the new list
     *
     * Result: Modifying the clone's medical history does NOT affect the original!
     *
     * @return a deep copy of this patient
     */
    @Override
    public Patient clone() {
        try {
            // Step 1: Shallow clone the Patient object
            Patient cloned = (Patient) super.clone();

            // Step 2: Create new ArrayList for medical history
            cloned.medicalHistory = new ArrayList<>();

            // Step 3: Deep copy each MedicalCondition
            for (MedicalCondition condition : this.medicalHistory) {
                cloned.medicalHistory.add(condition.clone());
            }

            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable not supported", e);
        }
    }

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
     * Returns an unmodifiable view of the medical history.
     * This is defensive programming - prevents external code from modifying the internal list.
     *
     * @return an unmodifiable list of medical conditions
     */
    public List<MedicalCondition> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    /**
     * Returns a deep copy of the medical history list.
     * Each MedicalCondition in the returned list is a clone.
     *
     * @return a new list with cloned medical conditions
     */
    public List<MedicalCondition> getMedicalHistoryDeepCopy() {
        return medicalHistory.stream()
            .map(MedicalCondition::clone)
            .collect(Collectors.toList());
    }

    /**
     * Clears all medical history.
     * Use with caution!
     */
    public void clearMedicalHistory() {
        this.medicalHistory.clear();
    }

    // Getters and setters with validation

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = validateAge(age);
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = validateContact(contactNumber);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = validateBloodGroup(bloodGroup);
    }

    /**
     * Checks equality based on patientId.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Patient patient = (Patient) o;
        return Objects.equals(patientId, patient.patientId);
    }

    /**
     * Returns the hash code based on patientId.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(patientId);
    }

    /**
     * Returns a string representation of this patient.
     *
     * @return a formatted string with all patient details
     */
    @Override
    public String toString() {
        return "Patient{" +
                "patientId='" + patientId + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", contactNumber='" + contactNumber + '\'' +
                ", email='" + email + '\'' +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", medicalHistoryCount=" + medicalHistory.size() +
                '}';
    }
}
