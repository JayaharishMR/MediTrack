package com.airtribe.meditrack.controller;

import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.patterns.BillFactory;
import com.airtribe.meditrack.service.MediTrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Bill entity operations.
 * Provides endpoints for bill generation, retrieval, and analytics.
 *
 * Base path: /api/bills
 *
 * @author MediTrack Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/bills")
public class BillController {

    @Autowired
    private MediTrackService mediTrackService;

    /**
     * Generate a consultation bill for an appointment.
     *
     * @param appointmentId the appointment ID
     * @param tax the tax percentage (default 18.0)
     * @return ResponseEntity with generated bill and HTTP 201 Created
     */
    @PostMapping("/consultation/{appointmentId}")
    public ResponseEntity<BillSummary> generateConsultationBill(
            @PathVariable String appointmentId,
            @RequestParam(defaultValue = "18.0") double tax) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(appointmentId);
            BillSummary bill = BillFactory.createConsultationBill(appointment, tax);
            mediTrackService.saveBill(bill);
            return new ResponseEntity<>(bill, HttpStatus.CREATED);
        } catch (AppointmentNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Generate a medication bill for an appointment.
     *
     * @param appointmentId the appointment ID
     * @param medicationCost the medication cost
     * @param tax the tax percentage (default 18.0)
     * @return ResponseEntity with generated bill and HTTP 201 Created
     */
    @PostMapping("/medication/{appointmentId}")
    public ResponseEntity<BillSummary> generateMedicationBill(
            @PathVariable String appointmentId,
            @RequestParam double medicationCost,
            @RequestParam(defaultValue = "18.0") double tax) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(appointmentId);
            BillSummary bill = BillFactory.createMedicationBill(appointment, medicationCost, tax);
            mediTrackService.saveBill(bill);
            return new ResponseEntity<>(bill, HttpStatus.CREATED);
        } catch (AppointmentNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Generate a comprehensive bill for an appointment.
     *
     * @param appointmentId the appointment ID
     * @param medicationCost the medication cost
     * @param testCharges the test charges
     * @param discount the discount amount
     * @param tax the tax percentage (default 18.0)
     * @return ResponseEntity with generated bill and HTTP 201 Created
     */
    @PostMapping("/comprehensive/{appointmentId}")
    public ResponseEntity<BillSummary> generateComprehensiveBill(
            @PathVariable String appointmentId,
            @RequestParam double medicationCost,
            @RequestParam double testCharges,
            @RequestParam(defaultValue = "0.0") double discount,
            @RequestParam(defaultValue = "18.0") double tax) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(appointmentId);
            BillSummary bill = BillFactory.createComprehensiveBill(
                    appointment, medicationCost, testCharges, discount, tax);
            mediTrackService.saveBill(bill);
            return new ResponseEntity<>(bill, HttpStatus.CREATED);
        } catch (AppointmentNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Generate a custom bill for an appointment.
     *
     * @param appointmentId the appointment ID
     * @param consultationFee the consultation fee
     * @param medicationCost the medication cost
     * @param testCharges the test charges
     * @param discount the discount amount
     * @param tax the tax percentage
     * @param billType the type of bill
     * @return ResponseEntity with generated bill and HTTP 201 Created
     */
    @PostMapping("/custom/{appointmentId}")
    public ResponseEntity<BillSummary> generateCustomBill(
            @PathVariable String appointmentId,
            @RequestParam double consultationFee,
            @RequestParam double medicationCost,
            @RequestParam double testCharges,
            @RequestParam double discount,
            @RequestParam double tax,
            @RequestParam String billType) {
        try {
            Appointment appointment = mediTrackService.findAppointmentById(appointmentId);
            BillSummary bill = BillFactory.createCustomBill(
                    appointment, consultationFee, medicationCost, testCharges, discount, tax, billType);
            mediTrackService.saveBill(bill);
            return new ResponseEntity<>(bill, HttpStatus.CREATED);
        } catch (AppointmentNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Get all bills.
     *
     * @return ResponseEntity with list of all bills
     */
    @GetMapping
    public ResponseEntity<List<BillSummary>> getAllBills() {
        List<BillSummary> bills = mediTrackService.getAllBills();
        return new ResponseEntity<>(bills, HttpStatus.OK);
    }

    /**
     * Get bill by ID.
     *
     * @param id the bill ID
     * @return ResponseEntity with bill if found, 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<BillSummary> getBillById(@PathVariable String id) {
        return mediTrackService.getBillStore()
                .findById(id)
                .map(bill -> new ResponseEntity<>(bill, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Get bills by appointment ID.
     *
     * @param appointmentId the appointment ID
     * @return ResponseEntity with list of bills
     */
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<List<BillSummary>> getBillsByAppointment(@PathVariable String appointmentId) {
        List<BillSummary> bills = mediTrackService.getBillStore()
                .findByPredicate(bill -> bill.getAppointmentId().equals(appointmentId));
        return new ResponseEntity<>(bills, HttpStatus.OK);
    }

    /**
     * Get bills by patient name.
     *
     * @param patientName the patient name
     * @return ResponseEntity with list of bills
     */
    @GetMapping("/patient/{patientName}")
    public ResponseEntity<List<BillSummary>> getBillsByPatient(@PathVariable String patientName) {
        List<BillSummary> bills = mediTrackService.getBillStore()
                .findByPredicate(bill -> bill.getPatientName().equalsIgnoreCase(patientName));
        return new ResponseEntity<>(bills, HttpStatus.OK);
    }

    /**
     * Get bills by doctor name.
     *
     * @param doctorName the doctor name
     * @return ResponseEntity with list of bills
     */
    @GetMapping("/doctor/{doctorName}")
    public ResponseEntity<List<BillSummary>> getBillsByDoctor(@PathVariable String doctorName) {
        List<BillSummary> bills = mediTrackService.getBillStore()
                .findByPredicate(bill -> bill.getDoctorName().equalsIgnoreCase(doctorName));
        return new ResponseEntity<>(bills, HttpStatus.OK);
    }

    /**
     * Get total revenue.
     *
     * @return ResponseEntity with total revenue
     */
    @GetMapping("/analytics/total-revenue")
    public ResponseEntity<Double> getTotalRevenue() {
        double revenue = mediTrackService.getTotalRevenue();
        return new ResponseEntity<>(revenue, HttpStatus.OK);
    }

    /**
     * Get average bill amount by type.
     *
     * @return ResponseEntity with map of bill type to average amount
     */
    @GetMapping("/analytics/average-by-type")
    public ResponseEntity<Map<String, Double>> getAverageBillAmountByType() {
        Map<String, Double> analytics = mediTrackService.getAverageBillAmountByType();
        return new ResponseEntity<>(analytics, HttpStatus.OK);
    }
}
