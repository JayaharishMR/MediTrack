package com.airtribe.meditrack.controller;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.service.MediTrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Doctor entity operations.
 * Provides endpoints for CRUD operations and doctor-specific queries.
 *
 * Base path: /api/doctors
 *
 * @author MediTrack Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private MediTrackService mediTrackService;

    /**
     * Register a new doctor.
     *
     * @param doctor the doctor to register
     * @return ResponseEntity with registered doctor and HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<Doctor> registerDoctor(@RequestBody Doctor doctor) {
        try {
            mediTrackService.registerDoctor(doctor);
            return new ResponseEntity<>(doctor, HttpStatus.CREATED);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all doctors.
     *
     * @return ResponseEntity with list of all doctors
     */
    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        List<Doctor> doctors = mediTrackService.getAllDoctors();
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    /**
     * Get doctor by ID.
     *
     * @param id the doctor ID
     * @return ResponseEntity with doctor if found, 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable String id) {
        return mediTrackService.getDoctorStore()
                .findById(id)
                .map(doctor -> new ResponseEntity<>(doctor, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Update doctor information.
     *
     * @param id the doctor ID
     * @param doctor the updated doctor information
     * @return ResponseEntity with updated doctor
     */
    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable String id, @RequestBody Doctor doctor) {
        try {
            mediTrackService.getDoctorStore().update(id, doctor);
            return new ResponseEntity<>(doctor, HttpStatus.OK);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Delete doctor by ID.
     *
     * @param id the doctor ID
     * @return ResponseEntity with HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable String id) {
        try {
            mediTrackService.getDoctorStore().delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Find doctors by specialization.
     *
     * @param specialization the specialization to search for
     * @return ResponseEntity with list of doctors
     */
    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<List<Doctor>> getDoctorsBySpecialization(@PathVariable String specialization) {
        List<Doctor> doctors = mediTrackService.findDoctorsBySpecialization(specialization);
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    /**
     * Find available doctors with minimum experience.
     *
     * @param minExperience minimum years of experience
     * @return ResponseEntity with list of available doctors
     */
    @GetMapping("/available")
    public ResponseEntity<List<Doctor>> getAvailableDoctors(@RequestParam(defaultValue = "0") int minExperience) {
        List<Doctor> doctors = mediTrackService.findAvailableDoctors(minExperience);
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    /**
     * Find doctors by fee range.
     *
     * @param minFee minimum consultation fee
     * @param maxFee maximum consultation fee
     * @return ResponseEntity with list of doctors in fee range
     */
    @GetMapping("/fee-range")
    public ResponseEntity<List<Doctor>> getDoctorsByFeeRange(
            @RequestParam double minFee,
            @RequestParam double maxFee) {
        List<Doctor> doctors = mediTrackService.findDoctorsByFeeRange(minFee, maxFee);
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    /**
     * Get average consultation fee by specialization.
     *
     * @return ResponseEntity with map of specialization to average fee
     */
    @GetMapping("/analytics/average-fee-by-specialization")
    public ResponseEntity<Map<String, Double>> getAverageFeeBySpecialization() {
        Map<String, Double> analytics = mediTrackService.getAverageConsultationFeeBySpecialization();
        return new ResponseEntity<>(analytics, HttpStatus.OK);
    }

    /**
     * Get top doctors by appointment count.
     *
     * @param topN number of top doctors to retrieve
     * @return ResponseEntity with map of doctor names to appointment counts
     */
    @GetMapping("/analytics/top-by-appointments")
    public ResponseEntity<List<Map.Entry<String, Long>>> getTopDoctorsByAppointments(@RequestParam(defaultValue = "5") int topN) {
        List<Map.Entry<String, Long>> topDoctors = mediTrackService.getTopDoctorsByAppointmentCount(topN);
        return new ResponseEntity<>(topDoctors, HttpStatus.OK);
    }
}
