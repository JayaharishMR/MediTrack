package com.airtribe.meditrack.controller;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.MedicalCondition;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.service.MediTrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Patient entity operations.
 * Provides endpoints for CRUD operations and patient-specific queries.
 *
 * Base path: /api/patients
 *
 * @author MediTrack Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private MediTrackService mediTrackService;

    /**
     * Register a new patient.
     *
     * @param patient the patient to register
     * @return ResponseEntity with registered patient and HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<Patient> registerPatient(@RequestBody Patient patient) {
        try {
            mediTrackService.registerPatient(patient);
            return new ResponseEntity<>(patient, HttpStatus.CREATED);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all patients.
     *
     * @return ResponseEntity with list of all patients
     */
    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        List<Patient> patients = mediTrackService.getAllPatients();
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    /**
     * Get patient by ID.
     *
     * @param id the patient ID
     * @return ResponseEntity with patient if found, 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable String id) {
        return mediTrackService.getPatientStore()
                .findById(id)
                .map(patient -> new ResponseEntity<>(patient, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Update patient information.
     *
     * @param id the patient ID
     * @param patient the updated patient information
     * @return ResponseEntity with updated patient
     */
    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable String id, @RequestBody Patient patient) {
        try {
            mediTrackService.getPatientStore().update(id, patient);
            return new ResponseEntity<>(patient, HttpStatus.OK);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Delete patient by ID.
     *
     * @param id the patient ID
     * @return ResponseEntity with HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable String id) {
        try {
            mediTrackService.getPatientStore().delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (InvalidDataException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Find patients by age range.
     *
     * @param minAge minimum age
     * @param maxAge maximum age
     * @return ResponseEntity with list of patients
     */
    @GetMapping("/age-range")
    public ResponseEntity<List<Patient>> getPatientsByAgeRange(
            @RequestParam int minAge,
            @RequestParam int maxAge) {
        List<Patient> patients = mediTrackService.findPatientsByAgeRange(minAge, maxAge);
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    /**
     * Find patients with a specific condition.
     *
     * @param condition the medical condition to search for
     * @return ResponseEntity with list of patients
     */
    @GetMapping("/condition/{condition}")
    public ResponseEntity<List<Patient>> getPatientsByCondition(@PathVariable String condition) {
        List<Patient> patients = mediTrackService.findPatientsWithCondition(condition);
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    /**
     * Group patients by blood group.
     *
     * @return ResponseEntity with map of blood group to list of patients
     */
    @GetMapping("/group-by-blood-group")
    public ResponseEntity<Map<String, List<Patient>>> getPatientsByBloodGroup() {
        Map<String, List<Patient>> grouped = mediTrackService.groupPatientsByBloodGroup();
        return new ResponseEntity<>(grouped, HttpStatus.OK);
    }

    /**
     * Add medical condition to patient.
     *
     * @param id the patient ID
     * @param condition the medical condition to add
     * @return ResponseEntity with updated patient
     */
    @PostMapping("/{id}/medical-history")
    public ResponseEntity<Patient> addMedicalCondition(
            @PathVariable String id,
            @RequestBody MedicalCondition condition) {
        return mediTrackService.getPatientStore()
                .findById(id)
                .map(patient -> {
                    patient.addMedicalCondition(condition);
                    mediTrackService.getPatientStore().update(id, patient);
                    return new ResponseEntity<>(patient, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Get patient's medical history.
     *
     * @param id the patient ID
     * @return ResponseEntity with list of medical conditions
     */
    @GetMapping("/{id}/medical-history")
    public ResponseEntity<List<MedicalCondition>> getMedicalHistory(@PathVariable String id) {
        return mediTrackService.getPatientStore()
                .findById(id)
                .map(patient -> new ResponseEntity<>(patient.getMedicalHistory(), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Get average patient age.
     *
     * @return ResponseEntity with average age
     */
    @GetMapping("/analytics/average-age")
    public ResponseEntity<Double> getAverageAge() {
        double averageAge = mediTrackService.getAveragePatientAge();
        return new ResponseEntity<>(averageAge, HttpStatus.OK);
    }

    /**
     * Get most common medical conditions.
     *
     * @return ResponseEntity with map of condition to count (sorted by frequency)
     */
    @GetMapping("/analytics/common-conditions")
    public ResponseEntity<Map<String, Long>> getCommonConditions() {
        Map<String, Long> conditions = mediTrackService.getMostCommonConditions();
        return new ResponseEntity<>(conditions, HttpStatus.OK);
    }
}
