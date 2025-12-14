package com.airtribe.meditrack.controller;

import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.service.MediTrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Appointment entity operations.
 * Provides endpoints for CRUD operations and appointment-specific queries.
 *
 * Base path: /api/appointments
 *
 * @author MediTrack Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private MediTrackService mediTrackService;

    /**
     * Schedule a new appointment.
     *
     * @param appointment the appointment to schedule
     * @return ResponseEntity with scheduled appointment and HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<Appointment> scheduleAppointment(@RequestBody Appointment appointment) {
        try {
            mediTrackService.scheduleAppointment(appointment);
            return new ResponseEntity<>(appointment, HttpStatus.CREATED);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all appointments.
     *
     * @return ResponseEntity with list of all appointments
     */
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        List<Appointment> appointments = mediTrackService.getAllAppointments();
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Get appointment by ID.
     *
     * @param id the appointment ID
     * @return ResponseEntity with appointment if found, 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable String id) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(id);
            return new ResponseEntity<>(appointment, HttpStatus.OK);
        } catch (AppointmentNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Update appointment information.
     *
     * @param id the appointment ID
     * @param appointment the updated appointment information
     * @return ResponseEntity with updated appointment
     */
    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable String id, @RequestBody Appointment appointment) {
        try {
            mediTrackService.getAppointmentStore().update(id, appointment);
            return new ResponseEntity<>(appointment, HttpStatus.OK);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Cancel an appointment.
     *
     * @param id the appointment ID
     * @return ResponseEntity with HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelAppointment(@PathVariable String id) {
        try {
            mediTrackService.getAppointmentStore().delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Update appointment status.
     *
     * @param id the appointment ID
     * @param status the new status
     * @return ResponseEntity with updated appointment
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Appointment> updateStatus(@PathVariable String id, @RequestParam String status) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(id);
            appointment.updateStatus(status);
            mediTrackService.getAppointmentStore().update(id, appointment);
            return new ResponseEntity<>(appointment, HttpStatus.OK);
        } catch (AppointmentNotFoundException | InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Reschedule an appointment.
     *
     * @param id the appointment ID
     * @param newDateTime the new date and time
     * @return ResponseEntity with updated appointment
     */
    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<Appointment> rescheduleAppointment(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newDateTime) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(id);
            appointment.reschedule(newDateTime);
            mediTrackService.getAppointmentStore().update(id, appointment);
            return new ResponseEntity<>(appointment, HttpStatus.OK);
        } catch (AppointmentNotFoundException | InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Find appointments by doctor ID.
     *
     * @param doctorId the doctor ID
     * @return ResponseEntity with list of appointments
     */
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByDoctor(@PathVariable String doctorId) {
        List<Appointment> appointments = mediTrackService.findAppointmentsByDoctor(doctorId);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Find appointments by patient ID.
     *
     * @param patientId the patient ID
     * @return ResponseEntity with list of appointments
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByPatient(@PathVariable String patientId) {
        List<Appointment> appointments = mediTrackService.findAppointmentsByPatient(patientId);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Find appointments by status.
     *
     * @param status the appointment status
     * @return ResponseEntity with list of appointments
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Appointment>> getAppointmentsByStatus(@PathVariable String status) {
        List<Appointment> appointments = mediTrackService.findAppointmentsByStatus(status);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Find appointments in date range.
     *
     * @param start start date and time
     * @param end end date and time
     * @return ResponseEntity with list of appointments
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<Appointment>> getAppointmentsInDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<Appointment> appointments = mediTrackService.findAppointmentsInDateRange(start, end);
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    /**
     * Get appointment count per doctor.
     *
     * @return ResponseEntity with map of doctor name to appointment count
     */
    @GetMapping("/analytics/count-per-doctor")
    public ResponseEntity<Map<String, Long>> getAppointmentCountPerDoctor() {
        Map<String, Long> analytics = mediTrackService.getAppointmentCountPerDoctor();
        return new ResponseEntity<>(analytics, HttpStatus.OK);
    }
}
