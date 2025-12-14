package com.airtribe.meditrack.patterns;

import com.airtribe.meditrack.entity.Appointment;

import java.time.format.DateTimeFormatter;

/**
 * Implementation of AppointmentObserver that simulates sending email notifications.
 * In a real system, this would integrate with an email service (SMTP, SendGrid, etc.).
 *
 * Design Pattern: Observer
 * Purpose: Send email notifications for appointment changes
 *
 * @author MediTrack Team
 * @version 1.0
 */
public class EmailNotificationObserver implements AppointmentObserver {

    /**
     * Date/time formatter for email content.
     */
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a");

    /**
     * Called when an appointment is updated.
     * Simulates sending an email notification to the patient.
     *
     * @param appointment the appointment that was updated
     * @param message a description of what changed
     */
    @Override
    public void onAppointmentUpdate(Appointment appointment, String message) {
        String email = formatEmail(appointment, message);
        simulateEmailSending(email);
    }

    /**
     * Formats the email content.
     *
     * @param appointment the appointment
     * @param message the update message
     * @return formatted email content
     */
    private String formatEmail(Appointment appointment, String message) {
        StringBuilder email = new StringBuilder();

        email.append("========================================\n");
        email.append("          EMAIL NOTIFICATION\n");
        email.append("========================================\n\n");

        email.append("To: ").append(appointment.getPatient().getEmail()).append("\n");
        email.append("From: noreply@meditrack.com\n");
        email.append("Subject: Appointment Update - ").append(appointment.getAppointmentId()).append("\n\n");

        email.append("Dear ").append(appointment.getPatient().getName()).append(",\n\n");

        email.append(message).append("\n\n");

        email.append("Appointment Details:\n");
        email.append("-------------------\n");
        email.append("Appointment ID: ").append(appointment.getAppointmentId()).append("\n");
        email.append("Doctor: ").append(appointment.getDoctor().getName()).append("\n");
        email.append("Specialization: ").append(appointment.getDoctor().getSpecialization()).append("\n");
        email.append("Date/Time: ").append(appointment.getAppointmentDateTime().format(FORMATTER)).append("\n");
        email.append("Status: ").append(appointment.getStatus()).append("\n");
        email.append("Purpose: ").append(appointment.getPurpose()).append("\n\n");

        email.append("If you have any questions, please contact us at:\n");
        email.append("Email: support@meditrack.com\n");
        email.append("Phone: +91 9876543210\n\n");

        email.append("Best regards,\n");
        email.append("MediTrack Team\n\n");

        email.append("========================================\n");

        return email.toString();
    }

    /**
     * Simulates sending an email by printing it to the console.
     * In a real system, this would call an email service API.
     *
     * @param emailContent the formatted email content
     */
    private void simulateEmailSending(String emailContent) {
        System.out.println("\n[EMAIL SENT]");
        System.out.println(emailContent);
    }
}
