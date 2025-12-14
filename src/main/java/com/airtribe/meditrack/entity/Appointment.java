package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.patterns.AppointmentObserver;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Represents an Appointment in the MediTrack system.
 *
 * CRITICAL DESIGN FEATURES:
 * - Stores FULL Doctor and Patient object references (not just IDs)
 * - Implements 3-level deep copy: Appointment → Doctor, Patient → MedicalConditions
 * - Integrates Observer pattern for notifications
 * - transient observers list (not serialized)
 *
 */
public class Appointment implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * Valid appointment statuses.
     */
    private static final List<String> VALID_STATUSES = Arrays.asList(
        "SCHEDULED", "COMPLETED", "CANCELLED"
    );

    /**
     * Unique, immutable identifier for this appointment.
     */
    private final String appointmentId;

    /**
     * FULL Doctor object reference (not just ID).
     * This simplifies access but requires careful cloning.
     */
    private Doctor doctor;

    /**
     * FULL Patient object reference (not just ID).
     * This simplifies access but requires careful cloning.
     */
    private Patient patient;

    /**
     * Date and time of the appointment.
     */
    private LocalDateTime appointmentDateTime;

    /**
     * Current status: SCHEDULED, COMPLETED, or CANCELLED.
     */
    private String status;

    /**
     * Purpose/reason for the appointment.
     */
    private String purpose;

    /**
     * Additional notes about the appointment.
     */
    private String notes;

    /**
     * List of observers to be notified of appointment changes.
     * Marked transient - not serialized with the appointment.
     */
    private transient List<AppointmentObserver> observers;

    /**
     * Constructs a new Appointment with validation.
     *
     * @param doctor the doctor for this appointment (cannot be null)
     * @param patient the patient for this appointment (cannot be null)
     * @param dateTime the appointment date/time (cannot be null or in the past)
     * @param purpose the purpose of the appointment (cannot be empty)
     * @throws InvalidDataException if any validation fails
     */
    public Appointment(Doctor doctor, Patient patient, LocalDateTime dateTime, String purpose) {
        this.appointmentId = IdGenerator.getInstance().generateAppointmentId();
        this.doctor = validateDoctor(doctor);
        this.patient = validatePatient(patient);
        this.appointmentDateTime = validateDateTime(dateTime);
        this.purpose = validatePurpose(purpose);
        this.status = "SCHEDULED";
        this.notes = "";
        this.observers = new ArrayList<>();
    }

    /**
     * Validates the doctor.
     *
     * @param doctor the doctor to validate
     * @return the validated doctor
     * @throws InvalidDataException if doctor is null
     */
    private Doctor validateDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new InvalidDataException("Doctor cannot be null");
        }
        return doctor;
    }

    /**
     * Validates the patient.
     *
     * @param patient the patient to validate
     * @return the validated patient
     * @throws InvalidDataException if patient is null
     */
    private Patient validatePatient(Patient patient) {
        if (patient == null) {
            throw new InvalidDataException("Patient cannot be null");
        }
        return patient;
    }

    /**
     * Validates the appointment date/time.
     *
     * @param dateTime the date/time to validate
     * @return the validated date/time
     * @throws InvalidDataException if date/time is null or in the past
     */
    private LocalDateTime validateDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new InvalidDataException("Appointment date/time cannot be null");
        }
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidDataException("Appointment must be scheduled in the future");
        }
        return dateTime;
    }

    /**
     * Validates the purpose.
     *
     * @param purpose the purpose to validate
     * @return the validated purpose
     * @throws InvalidDataException if purpose is null or empty
     */
    private String validatePurpose(String purpose) {
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new InvalidDataException("Purpose cannot be empty");
        }
        return purpose.trim();
    }

    /**
     * Creates a DEEP COPY of this Appointment.
     *
     * This is the MOST CRITICAL method demonstrating 3-level deep copy:
     *
     * Level 1: Clone the Appointment object itself
     * Level 2: Clone the Doctor and Patient objects
     * Level 3: Patient.clone() automatically clones all MedicalConditions
     *
     * Result: Complete independence at ALL levels!
     *
     * @return a deep copy of this appointment
     */
    @Override
    public Appointment clone() {
        try {
            // Level 1: Shallow clone of Appointment
            Appointment cloned = (Appointment) super.clone();

            // Level 2: Deep copy Doctor and Patient
            cloned.doctor = this.doctor.clone();
            cloned.patient = this.patient.clone(); // This also clones medical history (Level 3)!

            // LocalDateTime is immutable in Java 8+, no need to clone
            // Strings are immutable, no need to clone

            // Create new observers list (don't copy observers to the clone)
            cloned.observers = new ArrayList<>();

            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable not supported", e);
        }
    }

    /**
     * Adds an observer to be notified of appointment changes.
     *
     * @param observer the observer to add
     */
    public void addObserver(AppointmentObserver observer) {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        if (observer != null) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the notification list.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(AppointmentObserver observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    /**
     * Notifies all observers of an appointment change.
     *
     * @param message the message describing the change
     */
    private void notifyObservers(String message) {
        if (observers != null) {
            for (AppointmentObserver observer : observers) {
                observer.onAppointmentUpdate(this, message);
            }
        }
    }

    /**
     * Updates the appointment status and notifies observers.
     *
     * @param newStatus the new status (SCHEDULED, COMPLETED, or CANCELLED)
     * @throws InvalidDataException if status is invalid
     */
    public void updateStatus(String newStatus) {
        if (!VALID_STATUSES.contains(newStatus)) {
            throw new InvalidDataException(
                "Invalid status: " + newStatus +
                ". Must be one of: " + VALID_STATUSES
            );
        }

        String oldStatus = this.status;
        this.status = newStatus;
        notifyObservers("Status changed from " + oldStatus + " to " + newStatus);
    }

    /**
     * Reschedules the appointment to a new date/time and notifies observers.
     *
     * @param newDateTime the new date/time
     * @throws InvalidDataException if new date/time is invalid
     */
    public void reschedule(LocalDateTime newDateTime) {
        LocalDateTime oldDateTime = this.appointmentDateTime;
        this.appointmentDateTime = validateDateTime(newDateTime);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        notifyObservers("Rescheduled from " + oldDateTime.format(formatter) +
                       " to " + newDateTime.format(formatter));
    }

    /**
     * Marks the appointment as completed.
     */
    public void complete() {
        updateStatus("COMPLETED");
    }

    /**
     * Cancels the appointment.
     */
    public void cancel() {
        updateStatus("CANCELLED");
    }

    // Getters and setters

    public String getAppointmentId() {
        return appointmentId;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = validateDoctor(doctor);
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = validatePatient(patient);
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = validateDateTime(appointmentDateTime);
    }

    public String getStatus() {
        return status;
    }

    /**
     * Sets the status directly without notification.
     * Use updateStatus() instead if you want to notify observers.
     *
     * @param status the status to set
     */
    public void setStatus(String status) {
        if (!VALID_STATUSES.contains(status)) {
            throw new InvalidDataException("Invalid status: " + status);
        }
        this.status = status;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = validatePurpose(purpose);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes : "";
    }

    /**
     * Checks equality based on appointmentId.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appointment that = (Appointment) o;
        return Objects.equals(appointmentId, that.appointmentId);
    }

    /**
     * Returns the hash code based on appointmentId.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(appointmentId);
    }

    /**
     * Returns a string representation of this appointment.
     *
     * @return a formatted string with all appointment details
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "Appointment{" +
                "appointmentId='" + appointmentId + '\'' +
                ", doctorName='" + (doctor != null ? doctor.getName() : "N/A") + '\'' +
                ", patientName='" + (patient != null ? patient.getName() : "N/A") + '\'' +
                ", appointmentDateTime=" + appointmentDateTime.format(formatter) +
                ", status='" + status + '\'' +
                ", purpose='" + purpose + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}
