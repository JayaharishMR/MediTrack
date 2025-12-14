package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe Singleton class for generating unique IDs for all entities in the system.
 * Uses double-checked locking for lazy initialization and AtomicInteger for thread-safe counter increments.
 *
 * Design Pattern: Singleton
 * Thread Safety: Yes (volatile instance + synchronized block + AtomicInteger)
 *
 * @author MediTrack Team
 * @version 1.0
 */
public class IdGenerator {

    /**
     * Volatile instance ensures visibility across threads.
     * Double-checked locking pattern for thread-safe lazy initialization.
     */
    private static volatile IdGenerator instance;

    /**
     * AtomicInteger ensures thread-safe counter increments without explicit synchronization.
     */
    private final AtomicInteger counter;

    /**
     * Private constructor prevents direct instantiation.
     * Initializes the counter starting from 1000.
     */
    private IdGenerator() {
        this.counter = new AtomicInteger(1000);
    }

    /**
     * Static block for any class-level initialization.
     * Can be used to initialize constants or perform one-time setup.
     */
    static {
        // Static block demonstration
        System.out.println("IdGenerator class loaded. Ready to generate unique IDs.");
    }

    /**
     * Returns the singleton instance of IdGenerator.
     * Uses double-checked locking for thread-safe lazy initialization.
     *
     * @return the singleton instance
     */
    public static IdGenerator getInstance() {
        if (instance == null) {
            synchronized (IdGenerator.class) {
                if (instance == null) {
                    instance = new IdGenerator();
                }
            }
        }
        return instance;
    }

    /**
     * Generates a unique ID with the specified prefix.
     * Format: PREFIX-NNNNNN (e.g., PAT-001001, DOC-001002)
     *
     * @param prefix the prefix for the ID (e.g., "PAT", "DOC", "APPT", "BILL", "COND")
     * @return a unique ID string
     * @throws InvalidDataException if prefix is null or empty
     */
    public String generateId(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new InvalidDataException("Prefix cannot be empty");
        }

        // AtomicInteger.incrementAndGet() is thread-safe
        int id = counter.incrementAndGet();

        // Format: PREFIX-NNNNNN (e.g., PAT-001001)
        return prefix + "-" + String.format("%06d", id);
    }

    /**
     * Generates a unique ID for a Patient.
     *
     * @return a unique patient ID (format: PAT-NNNNNN)
     */
    public String generatePatientId() {
        return generateId("PAT");
    }

    /**
     * Generates a unique ID for a Doctor.
     *
     * @return a unique doctor ID (format: DOC-NNNNNN)
     */
    public String generateDoctorId() {
        return generateId("DOC");
    }

    /**
     * Generates a unique ID for an Appointment.
     *
     * @return a unique appointment ID (format: APPT-NNNNNN)
     */
    public String generateAppointmentId() {
        return generateId("APPT");
    }

    /**
     * Generates a unique ID for a Bill.
     *
     * @return a unique bill ID (format: BILL-NNNNNN)
     */
    public String generateBillId() {
        return generateId("BILL");
    }

    /**
     * Generates a unique ID for a Medical Condition.
     *
     * @return a unique condition ID (format: COND-NNNNNN)
     */
    public String generateConditionId() {
        return generateId("COND");
    }

    /**
     * Resets the counter to 1000.
     * Useful for testing purposes to get predictable IDs.
     * WARNING: Not thread-safe for concurrent ID generation.
     */
    public synchronized void reset() {
        counter.set(1000);
    }

    /**
     * Gets the current counter value (for testing purposes).
     *
     * @return the current counter value
     */
    public int getCurrentCount() {
        return counter.get();
    }

    /**
     * Prevents cloning of the singleton instance.
     *
     * @throws CloneNotSupportedException always
     */
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Cannot clone singleton IdGenerator");
    }
}
