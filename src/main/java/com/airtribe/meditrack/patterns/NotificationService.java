package com.airtribe.meditrack.patterns;

import com.airtribe.meditrack.entity.Appointment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementation of AppointmentObserver that logs notifications in memory.
 * Can be used for tracking appointment changes and displaying notifications to users.
 *
 * Design Pattern: Observer
 * Purpose: Log and track all appointment changes
 *
 * @author MediTrack Team
 * @version 1.0
 */
public class NotificationService implements AppointmentObserver {

    /**
     * In-memory log of all notifications.
     */
    private final List<String> notificationLog;

    /**
     * Date/time formatter for timestamps.
     */
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Constructs a new NotificationService with an empty notification log.
     */
    public NotificationService() {
        this.notificationLog = new ArrayList<>();
    }

    /**
     * Called when an appointment is updated.
     * Logs the notification with timestamp and appointment details.
     *
     * @param appointment the appointment that was updated
     * @param message a description of what changed
     */
    @Override
    public void onAppointmentUpdate(Appointment appointment, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);

        String notification = String.format(
                "[%s] Appointment %s - Patient: %s, Doctor: %s - %s",
                timestamp,
                appointment.getAppointmentId(),
                appointment.getPatient().getName(),
                appointment.getDoctor().getName(),
                message
        );

        notificationLog.add(notification);
        System.out.println("NOTIFICATION: " + notification);
    }

    /**
     * Returns an unmodifiable view of the notification log.
     *
     * @return list of all notifications
     */
    public List<String> getNotificationLog() {
        return Collections.unmodifiableList(notificationLog);
    }

    /**
     * Returns the most recent notification, or null if log is empty.
     *
     * @return the most recent notification
     */
    public String getLatestNotification() {
        if (notificationLog.isEmpty()) {
            return null;
        }
        return notificationLog.get(notificationLog.size() - 1);
    }

    /**
     * Returns the number of notifications logged.
     *
     * @return the count of notifications
     */
    public int getNotificationCount() {
        return notificationLog.size();
    }

    /**
     * Clears the notification log.
     */
    public void clearLog() {
        notificationLog.clear();
    }

    /**
     * Prints all notifications to the console.
     */
    public void printAllNotifications() {
        System.out.println("\n=== Notification Log (" + notificationLog.size() + " notifications) ===");
        for (String notification : notificationLog) {
            System.out.println(notification);
        }
        System.out.println("=== End of Notification Log ===\n");
    }
}
