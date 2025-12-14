package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.enums.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.Objects;

/**
 * Represents a Doctor in the MediTrack system.
 *
 * <p>This class extends Person to inherit common person attributes (name, contact, email)
 * and adds doctor-specific attributes (specialization, experience, fee).</p>
 *
 * <p><strong>Version 2.0 Changes:</strong></p>
 * <ul>
 *   <li>Now extends Person abstract class (eliminates code duplication)</li>
 *   <li>Uses Specialization enum instead of String (type-safe)</li>
 *   <li>Uses centralized Validator for validation</li>
 *   <li>Implements Searchable interface (via Person)</li>
 * </ul>
 *
 * <p><strong>Features:</strong></p>
 * <ul>
 *   <li>Immutable ID (final doctorId from Person)</li>
 *   <li>Comprehensive validation for all fields</li>
 *   <li>Serializable for persistence</li>
 *   <li>Cloneable for defensive copying</li>
 *   <li>Searchable for query operations</li>
 * </ul>
 *
 * @author MediTrack Team
 * @version 2.0
 * @see Person
 * @see Specialization
 */
public class Doctor extends Person {

    private static final long serialVersionUID = 1L;

    /**
     * Doctor's area of specialization (e.g., CARDIOLOGY, NEUROLOGY).
     * Uses type-safe enum instead of String.
     */
    private Specialization specialization;

    /**
     * Years of medical experience (0-70).
     */
    private int yearsOfExperience;

    /**
     * Consultation fee charged by the doctor (₹0 - ₹100,000).
     */
    private double consultationFee;

    /**
     * Indicates whether the doctor is currently available for appointments.
     * Defaults to true.
     */
    private boolean available;

    // ==================== CONSTRUCTORS ====================

    /**
     * Constructs a new Doctor with enum-based specialization (primary constructor).
     *
     * <p>This is the recommended constructor using type-safe Specialization enum.</p>
     *
     * @param name the doctor's name
     * @param specialization the area of specialization (enum)
     * @param contactNumber the contact number (must be 10 digits)
     * @param email the email address
     * @param yearsOfExperience years of experience (0-70)
     * @param consultationFee consultation fee (₹0 - ₹100,000)
     * @throws InvalidDataException if any validation fails
     */
    public Doctor(String name, Specialization specialization, String contactNumber,
                  String email, int yearsOfExperience, double consultationFee) {
        // Call Person constructor for common fields
        super(IdGenerator.getInstance().generateDoctorId(), name, contactNumber, email);

        // Validate and set doctor-specific fields
        this.specialization = validateSpecialization(specialization);
        this.yearsOfExperience = Validator.validateExperience(yearsOfExperience);
        this.consultationFee = Validator.validateConsultationFee(consultationFee);
        this.available = true; // Default to available
    }

    /**
     * Constructs a new Doctor with string-based specialization (backward compatibility).
     *
     * <p>This constructor accepts a String specialization and converts it to the
     * appropriate enum value. Provided for backward compatibility with existing code.</p>
     *
     * @param name the doctor's name
     * @param specialization the area of specialization (string, e.g., "Cardiology")
     * @param contactNumber the contact number (must be 10 digits)
     * @param email the email address
     * @param yearsOfExperience years of experience (0-70)
     * @param consultationFee consultation fee (₹0 - ₹100,000)
     * @throws InvalidDataException if any validation fails
     * @throws IllegalArgumentException if specialization string is invalid
     */
    public Doctor(String name, String specialization, String contactNumber,
                  String email, int yearsOfExperience, double consultationFee) {
        this(name, Specialization.fromString(specialization), contactNumber,
             email, yearsOfExperience, consultationFee);
    }

    // ==================== VALIDATION ====================

    /**
     * Validates the specialization enum.
     *
     * @param spec the specialization to validate
     * @return the validated specialization
     * @throws InvalidDataException if specialization is null
     */
    private Specialization validateSpecialization(Specialization spec) {
        if (spec == null) {
            throw new InvalidDataException("Specialization cannot be null");
        }
        return spec;
    }

    // ==================== CLONING ====================

    /**
     * Creates a shallow clone of this Doctor.
     *
     * <p>Since Doctor has no complex nested objects, shallow clone is sufficient.
     * Uses Person's shallowClone() method for consistent cloning behavior.</p>
     *
     * @return a clone of this doctor
     */
    @Override
    public Doctor clone() {
        return (Doctor) shallowClone();
    }

    // ==================== GETTERS ====================

    /**
     * Gets the doctor ID.
     *
     * <p>Convenience method that delegates to Person.getId().</p>
     *
     * @return the doctor ID
     */
    public String getDoctorId() {
        return id; // Inherited protected field from Person
    }

    /**
     * Gets the specialization enum.
     *
     * @return the specialization
     */
    public Specialization getSpecialization() {
        return specialization;
    }

    /**
     * Gets the specialization display name (for backward compatibility).
     *
     * <p>Useful for UI display and CSV export.</p>
     *
     * @return the specialization display name (e.g., "Cardiology")
     */
    public String getSpecializationName() {
        return specialization.getDisplayName();
    }

    /**
     * Gets years of experience.
     *
     * @return years of experience
     */
    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    /**
     * Gets consultation fee.
     *
     * @return consultation fee in INR
     */
    public double getConsultationFee() {
        return consultationFee;
    }

    /**
     * Checks if doctor is available.
     *
     * @return true if available, false otherwise
     */
    public boolean isAvailable() {
        return available;
    }

    // ==================== SETTERS ====================

    /**
     * Sets the specialization.
     *
     * @param specialization the new specialization
     * @throws InvalidDataException if specialization is null
     */
    public void setSpecialization(Specialization specialization) {
        this.specialization = validateSpecialization(specialization);
    }

    /**
     * Sets the specialization from string (for backward compatibility).
     *
     * @param specialization the specialization name
     * @throws IllegalArgumentException if specialization string is invalid
     */
    public void setSpecialization(String specialization) {
        this.specialization = Specialization.fromString(specialization);
    }

    /**
     * Sets years of experience.
     *
     * @param yearsOfExperience the years of experience (0-70)
     * @throws InvalidDataException if value is out of range
     */
    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = Validator.validateExperience(yearsOfExperience);
    }

    /**
     * Sets consultation fee.
     *
     * @param consultationFee the consultation fee (₹0 - ₹100,000)
     * @throws InvalidDataException if value is out of range
     */
    public void setConsultationFee(double consultationFee) {
        this.consultationFee = Validator.validateConsultationFee(consultationFee);
    }

    /**
     * Sets availability status.
     *
     * @param available true if available, false otherwise
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // ==================== OBJECT METHODS ====================

    /**
     * Checks equality based on doctorId.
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
     * Returns the hash code based on doctorId.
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
     * Returns a string representation of this doctor.
     *
     * @return a formatted string with all doctor details
     */
    @Override
    public String toString() {
        return "Doctor{" +
                "doctorId='" + id + '\'' +
                ", name='" + name + '\'' +
                ", specialization=" + specialization +
                ", contactNumber='" + contactNumber + '\'' +
                ", email='" + email + '\'' +
                ", yearsOfExperience=" + yearsOfExperience +
                ", consultationFee=" + consultationFee +
                ", available=" + available +
                '}';
    }

    // ==================== BUSINESS LOGIC ====================

    /**
     * Checks if this doctor can handle a specific specialization.
     *
     * @param spec the specialization to check
     * @return true if doctor's specialization matches
     */
    public boolean hasSpecialization(Specialization spec) {
        return this.specialization == spec;
    }

    /**
     * Checks if doctor has minimum required experience.
     *
     * @param minimumYears the minimum years required
     * @return true if doctor meets or exceeds the requirement
     */
    public boolean hasMinimumExperience(int minimumYears) {
        return this.yearsOfExperience >= minimumYears;
    }

    /**
     * Checks if consultation fee is within a budget range.
     *
     * @param maxBudget the maximum budget
     * @return true if fee is within budget
     */
    public boolean isWithinBudget(double maxBudget) {
        return this.consultationFee <= maxBudget;
    }

    /**
     * Calculates the total cost for multiple consultations.
     *
     * @param numberOfConsultations number of consultations
     * @return total cost
     */
    public double calculateTotalFee(int numberOfConsultations) {
        if (numberOfConsultations < 0) {
            throw new IllegalArgumentException("Number of consultations cannot be negative");
        }
        return this.consultationFee * numberOfConsultations;
    }
}
