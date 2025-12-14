package com.airtribe.meditrack.service;

import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.storage.DataStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Unified service layer for MediTrack system.
 * Demonstrates extensive use of Java Streams and Lambda expressions.
 *
 * Features demonstrated:
 * - Filtering with filter()
 * - Mapping with map() and flatMap()
 * - Sorting with sorted() and Comparator
 * - Collecting with Collectors (toList, groupingBy, averaging, counting)
 * - Aggregations (sum, average, count)
 * - Complex stream pipelines
 *
 * @author MediTrack Team
 * @version 1.0
 */
@Service
public class MediTrackService {

    private final DataStore<Doctor> doctorStore;
    private final DataStore<Patient> patientStore;
    private final DataStore<Appointment> appointmentStore;
    private final DataStore<BillSummary> billStore;

    /**
     * Constructs a new MediTrackService with empty data stores.
     */
    public MediTrackService() {
        this.doctorStore = new DataStore<>(Doctor::getDoctorId);
        this.patientStore = new DataStore<>(Patient::getPatientId);
        this.appointmentStore = new DataStore<>(Appointment::getAppointmentId);
        this.billStore = new DataStore<>(BillSummary::getBillId);
    }

    // ==================== Doctor Operations ====================

    public void registerDoctor(Doctor doctor) {
        doctorStore.save(doctor);
    }

    public Optional<Doctor> findDoctorById(String doctorId) {
        return doctorStore.findById(doctorId);
    }

    public List<Doctor> getAllDoctors() {
        return doctorStore.findAll();
    }

    /**
     * STREAM DEMO 1: Filter doctors by specialization and sort by experience.
     * Demonstrates: filter(), sorted(), Comparator, collect()
     */
    public List<Doctor> findDoctorsBySpecialization(String specialization) {
        return doctorStore.stream()
                .filter(doctor -> doctor.getSpecializationName().equalsIgnoreCase(specialization))
                .sorted(Comparator.comparing(Doctor::getYearsOfExperience).reversed())
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 2: Find available doctors with minimum experience.
     * Demonstrates: multiple filter() calls chained, sorted()
     */
    public List<Doctor> findAvailableDoctors(int minYearsExperience) {
        return doctorStore.stream()
                .filter(Doctor::isAvailable)
                .filter(doctor -> doctor.getYearsOfExperience() >= minYearsExperience)
                .sorted(Comparator.comparing(Doctor::getName))
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 3: Find doctors by consultation fee range.
     * Demonstrates: filter() with complex predicate, lambda expressions
     */
    public List<Doctor> findDoctorsByFeeRange(double minFee, double maxFee) {
        return doctorStore.stream()
                .filter(doctor -> doctor.getConsultationFee() >= minFee
                               && doctor.getConsultationFee() <= maxFee)
                .sorted(Comparator.comparing(Doctor::getConsultationFee))
                .collect(Collectors.toList());
    }

    // ==================== Patient Operations ====================

    public void registerPatient(Patient patient) {
        patientStore.save(patient);
    }

    public Optional<Patient> findPatientById(String patientId) {
        return patientStore.findById(patientId);
    }

    public List<Patient> getAllPatients() {
        return patientStore.findAll();
    }

    /**
     * STREAM DEMO 4: Find patients by age range.
     * Demonstrates: filter(), sorted()
     */
    public List<Patient> findPatientsByAgeRange(int minAge, int maxAge) {
        return patientStore.stream()
                .filter(patient -> patient.getAge() >= minAge && patient.getAge() <= maxAge)
                .sorted(Comparator.comparing(Patient::getName))
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 5: Find patients with specific medical condition.
     * Demonstrates: filter() with nested stream, anyMatch()
     */
    public List<Patient> findPatientsWithCondition(String conditionName) {
        return patientStore.stream()
                .filter(patient -> patient.getMedicalHistory().stream()
                        .anyMatch(condition -> condition.getConditionName()
                                .toLowerCase()
                                .contains(conditionName.toLowerCase())))
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 6: Group patients by blood group.
     * Demonstrates: Collectors.groupingBy()
     */
    public Map<String, List<Patient>> groupPatientsByBloodGroup() {
        return patientStore.stream()
                .collect(Collectors.groupingBy(Patient::getBloodGroup));
    }

    // ==================== Appointment Operations ====================

    public void scheduleAppointment(Appointment appointment) {
        appointmentStore.save(appointment);
    }

    public Appointment findAppointmentById(String appointmentId) {
        return appointmentStore.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found: " + appointmentId));
    }

    public List<Appointment> getAllAppointments() {
        return appointmentStore.findAll();
    }

    /**
     * STREAM DEMO 7: Find appointments by doctor.
     * Demonstrates: filter(), sorted() by date/time
     */
    public List<Appointment> findAppointmentsByDoctor(String doctorId) {
        return appointmentStore.stream()
                .filter(appt -> appt.getDoctor().getDoctorId().equals(doctorId))
                .sorted(Comparator.comparing(Appointment::getAppointmentDateTime))
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 8: Find appointments by patient.
     * Demonstrates: filter(), sorted() reversed
     */
    public List<Appointment> findAppointmentsByPatient(String patientId) {
        return appointmentStore.stream()
                .filter(appt -> appt.getPatient().getPatientId().equals(patientId))
                .sorted(Comparator.comparing(Appointment::getAppointmentDateTime).reversed())
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 9: Find appointments by status.
     * Demonstrates: filter() with equals()
     */
    public List<Appointment> findAppointmentsByStatus(String status) {
        return appointmentStore.stream()
                .filter(appt -> appt.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    /**
     * STREAM DEMO 10: Find appointments in date range.
     * Demonstrates: filter() with LocalDateTime comparison
     */
    public List<Appointment> findAppointmentsInDateRange(LocalDateTime start, LocalDateTime end) {
        return appointmentStore.stream()
                .filter(appt -> !appt.getAppointmentDateTime().isBefore(start)
                             && !appt.getAppointmentDateTime().isAfter(end))
                .sorted(Comparator.comparing(Appointment::getAppointmentDateTime))
                .collect(Collectors.toList());
    }

    // ==================== Bill Operations ====================

    public void generateBill(BillSummary bill) {
        billStore.save(bill);
    }

    public void saveBill(BillSummary bill) {
        billStore.save(bill);
    }

    public List<BillSummary> getAllBills() {
        return billStore.findAll();
    }

    public List<BillSummary> findBillsByPatient(String patientName) {
        return billStore.stream()
                .filter(bill -> bill.getPatientName().equals(patientName))
                .sorted(Comparator.comparing(BillSummary::getBillDate).reversed())
                .collect(Collectors.toList());
    }

    // ==================== ANALYTICS with Streams ====================

    /**
     * ANALYTICS 1: Calculate average consultation fee by specialization.
     * Demonstrates: groupingBy() with averagingDouble()
     */
    public Map<String, Double> getAverageConsultationFeeBySpecialization() {
        return doctorStore.stream()
                .collect(Collectors.groupingBy(
                        Doctor::getSpecializationName,
                        Collectors.averagingDouble(Doctor::getConsultationFee)
                ));
    }

    /**
     * ANALYTICS 2: Count appointments per doctor.
     * Demonstrates: groupingBy() with counting()
     */
    public Map<String, Long> getAppointmentCountPerDoctor() {
        return appointmentStore.stream()
                .collect(Collectors.groupingBy(
                        appt -> appt.getDoctor().getName(),
                        Collectors.counting()
                ));
    }

    /**
     * ANALYTICS 3: Calculate average patient age.
     * Demonstrates: mapToInt(), average()
     */
    public double getAveragePatientAge() {
        return patientStore.stream()
                .mapToInt(Patient::getAge)
                .average()
                .orElse(0.0);
    }

    /**
     * ANALYTICS 4: Find most common medical conditions.
     * Demonstrates: flatMap(), groupingBy(), sorted(), LinkedHashMap
     */
    public Map<String, Long> getMostCommonConditions() {
        return patientStore.stream()
                .flatMap(patient -> patient.getMedicalHistory().stream())
                .collect(Collectors.groupingBy(
                        MedicalCondition::getConditionName,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * ANALYTICS 5: Calculate total revenue from bills.
     * Demonstrates: mapToDouble(), sum()
     */
    public double getTotalRevenue() {
        return billStore.stream()
                .mapToDouble(BillSummary::getTotalAmount)
                .sum();
    }

    /**
     * ANALYTICS 6: Calculate average bill amount by type.
     * Demonstrates: groupingBy() with averagingDouble()
     */
    public Map<String, Double> getAverageBillAmountByType() {
        return billStore.stream()
                .collect(Collectors.groupingBy(
                        BillSummary::getBillType,
                        Collectors.averagingDouble(BillSummary::getTotalAmount)
                ));
    }

    /**
     * ANALYTICS 7: Get top N doctors by appointment count.
     * Demonstrates: groupingBy(), sorted(), limit(), complex pipeline
     */
    public List<Map.Entry<String, Long>> getTopDoctorsByAppointmentCount(int topN) {
        return appointmentStore.stream()
                .collect(Collectors.groupingBy(
                        appt -> appt.getDoctor().getName(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }

    // ==================== Data Store Getters (for persistence) ====================

    public DataStore<Doctor> getDoctorStore() {
        return doctorStore;
    }

    public DataStore<Patient> getPatientStore() {
        return patientStore;
    }

    public DataStore<Appointment> getAppointmentStore() {
        return appointmentStore;
    }

    public DataStore<BillSummary> getBillStore() {
        return billStore;
    }
}
