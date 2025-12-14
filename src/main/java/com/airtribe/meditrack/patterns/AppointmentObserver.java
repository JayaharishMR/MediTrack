package com.airtribe.meditrack.patterns;

import com.airtribe.meditrack.entity.Appointment;

/**
 * Functional interface for the Observer pattern.
 * Observers are notified when an appointment's state changes (status update, reschedule, etc.).
 *
 * Design Pattern: Observer
 * Use case: Send notifications when appointments are updated
 *
 * @author MediTrack Team
 * @version 1.0
 */
@FunctionalInterface
public interface AppointmentObserver {

    /**
     * Called when an appointment is updated.
     *
     * @param appointment the appointment that was updated
     * @param message a description of what changed
     */
    void onAppointmentUpdate(Appointment appointment, String message);
}
