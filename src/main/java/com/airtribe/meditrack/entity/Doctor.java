package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a Doctor in the MediTrack system.
 *
 * Features:
 * - Immutable ID (final doctorId)
 * - Comprehensive validation for all fields
 * - Serializable for persistence
 * - Cloneable for defensive copying
 * - Encapsulation with private fields
 *
 */
public class Doctor implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique, immutable identifier for this doctor.
     */
    private final String doctorId;

    /**
     * Doctor's full name.
     */
    private String name;

    /**
     * Doctor's area of specialization (e.g., "Cardiology", "Neurology").
     */
    private String specialization;

    /**
     * Doctor's contact number (must be 10 digits).
     */
    private String contactNumber;

    /**
     * Doctor's email address.
     */
    private String email;

    /**
     * Years of medical experience.
     */
    private int yearsOfExperience;

    /**
     * Consultation fee charged by the doctor.
     */
    private double consultationFee;

    /**
     * Indicates whether the doctor is currently available for appointments.
     */
    private boolean available;

    /**
     * Constructs a new Doctor with validation.
     *
     * @param name the doctor's name
     * @param specialization the area of specialization
     * @param contactNumber the contact number (must be 10 digits)
     * @param email the email address
     * @param yearsOfExperience years of experience (0-70)
     * @param consultationFee consultation fee (must be positive)
     * @throws InvalidDataException if any validation fails
     */
    public Doctor(String name, String specialization, String contactNumber,
                  String email, int yearsOfExperience, double consultationFee) {
        this.doctorId = IdGenerator.getInstance().generateDoctorId();
        this.name = validateName(name);
        this.specialization = validateSpecialization(specialization);
        this.contactNumber = validateContact(contactNumber);
        this.email = validateEmail(email);
        this.yearsOfExperience = validateExperience(yearsOfExperience);
        this.consultationFee = validateFee(consultationFee);
        this.available = true; // Default to available
    }

    /**
     * Validates the doctor's name.
     *
     * @param name the name to validate
     * @return the validated and trimmed name
     * @throws InvalidDataException if name is null or empty
     */
    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Doctor name cannot be empty");
        }
        return name.trim();
    }

    /**
     * Validates the specialization.
     *
     * @param spec the specialization to validate
     * @return the validated and trimmed specialization
     * @throws InvalidDataException if specialization is null or empty
     */
    private String validateSpecialization(String spec) {
        if (spec == null || spec.trim().isEmpty()) {
            throw new InvalidDataException("Specialization cannot be empty");
        }
        return spec.trim();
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
     * Validates years of experience (must be between 0 and 70).
     *
     * @param years the years to validate
     * @return the validated years
     * @throws InvalidDataException if years is out of range
     */
    private int validateExperience(int years) {
        if (years < 0 || years > 70) {
            throw new InvalidDataException("Years of experience must be between 0 and 70");
        }
        return years;
    }

    /**
     * Validates the consultation fee (must be between 0 and 100,000).
     *
     * @param fee the fee to validate
     * @return the validated fee
     * @throws InvalidDataException if fee is out of range
     */
    private double validateFee(double fee) {
        if (fee < 0 || fee > 100000) {
            throw new InvalidDataException("Consultation fee must be between 0 and 100,000");
        }
        return fee;
    }

    /**
     * Creates a shallow clone of this Doctor.
     * Since Doctor has no complex nested objects, shallow clone is sufficient.
     *
     * @return a clone of this doctor
     */
    @Override
    public Doctor clone() {
        try {
            return (Doctor) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable not supported", e);
        }
    }

    // Getters and setters with validation

    public String getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = validateSpecialization(specialization);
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

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = validateExperience(yearsOfExperience);
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = validateFee(consultationFee);
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Checks equality based on doctorId.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Doctor doctor = (Doctor) o;
        return Objects.equals(doctorId, doctor.doctorId);
    }

    /**
     * Returns the hash code based on doctorId.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(doctorId);
    }

    /**
     * Returns a string representation of this doctor.
     *
     * @return a formatted string with all doctor details
     */
    @Override
    public String toString() {
        return "Doctor{" +
                "doctorId='" + doctorId + '\'' +
                ", name='" + name + '\'' +
                ", specialization='" + specialization + '\'' +
                ", contactNumber='" + contactNumber + '\'' +
                ", email='" + email + '\'' +
                ", yearsOfExperience=" + yearsOfExperience +
                ", consultationFee=" + consultationFee +
                ", available=" + available +
                '}';
    }
}
