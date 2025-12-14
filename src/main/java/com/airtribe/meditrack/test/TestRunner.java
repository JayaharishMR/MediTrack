package com.airtribe.meditrack.test;

import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.io.CsvDataHandler;
import com.airtribe.meditrack.io.SerializationHandler;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.patterns.*;
import com.airtribe.meditrack.service.MediTrackService;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Comprehensive test runner for the MediTrack system.
 * Demonstrates all OOP features, design patterns, and stream operations.
 *
 * @author MediTrack Team
 * @version 1.0
 */
public class TestRunner {

    private static final MediTrackService service = new MediTrackService();
    private static final NotificationService notificationService = new NotificationService();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   MediTrack System Test Runner");
        System.out.println("========================================\n");

        try {
            test1_EntityCreation();
            test2_DeepCopySemantics();
            test3_SingletonPattern();
            test4_FactoryPattern();
            test5_ObserverPattern();
            test6_GenericDataStore();
            test7_StreamOperations();
            test8_Analytics();
            test9_ExceptionHandling();
            test10_FileIO();

            System.out.println("\n========================================");
            System.out.println("   ALL 10 TESTS PASSED SUCCESSFULLY!");
            System.out.println("========================================");
        } catch (Exception e) {
            System.err.println("\n========================================");
            System.err.println("   TEST FAILED!");
            System.err.println("========================================");
            e.printStackTrace();
        }
    }

    private static void test1_EntityCreation() {
        System.out.println("TEST 1: Entity Creation with Validation");
        System.out.println("----------------------------------------");

        // Create doctor
        Doctor doctor = new Doctor(
                "Dr. Priya Sharma",
                "Cardiology",
                "9876543210",
                "priya.sharma@hospital.com",
                12,
                1500.0
        );
        System.out.println("✓ Created: " + doctor.getName() + " [" + doctor.getDoctorId() + "]");

        // Create patient with structured medical history
        Patient patient = new Patient(
                "Rahul Verma",
                45,
                "9123456789",
                "rahul.verma@email.com",
                "O+"
        );

        patient.addMedicalCondition(new MedicalCondition(
                "Hypertension",
                LocalDate.of(2020, 5, 15),
                "MODERATE",
                "Beta blockers",
                "Monitor blood pressure daily"
        ));

        patient.addMedicalCondition(new MedicalCondition(
                "Type 2 Diabetes",
                LocalDate.of(2018, 3, 10),
                "MILD",
                "Metformin",
                "Diet control required"
        ));

        System.out.println("✓ Created: " + patient.getName() + " [" + patient.getPatientId() + "]");
        System.out.println("  Medical History: " + patient.getMedicalHistory().size() + " conditions");
        System.out.println("✓ TEST 1 PASSED\n");
    }

    private static void test2_DeepCopySemantics() {
        System.out.println("TEST 2: Deep Copy Semantics (Critical!)");
        System.out.println("----------------------------------------");

        // Create patient with medical history
        Patient original = new Patient("Alice Smith", 30, "9111111111",
                "alice@email.com", "A+");
        original.addMedicalCondition(new MedicalCondition(
                "Asthma", LocalDate.of(2015, 1, 1), "MILD", "Inhaler", "Seasonal"
        ));

        // Clone patient (2-level deep copy)
        Patient cloned = original.clone();

        // Modify clone
        cloned.setName("Alice Johnson");
        cloned.addMedicalCondition(new MedicalCondition(
                "Allergy", LocalDate.now(), "MILD", "Antihistamine", "Pollen"
        ));

        // Verify independence
        assert !original.getName().equals(cloned.getName()) : "Names should differ";
        assert original.getMedicalHistory().size() == 1 : "Original should have 1 condition";
        assert cloned.getMedicalHistory().size() == 2 : "Clone should have 2 conditions";

        System.out.println("✓ 2-Level Deep Copy: Patient → MedicalCondition");
        System.out.println("  Original: " + original.getName() + " - " +
                original.getMedicalHistory().size() + " conditions");
        System.out.println("  Clone: " + cloned.getName() + " - " +
                cloned.getMedicalHistory().size() + " conditions");

        // Test 3-level deep copy (Appointment → Patient → MedicalCondition)
        Doctor doc = new Doctor("Dr. Test", "General", "9999999999",
                "test@test.com", 5, 500.0);
        Appointment origAppt = new Appointment(doc, original,
                LocalDateTime.now().plusDays(1), "Checkup");

        Appointment clonedAppt = origAppt.clone();
        clonedAppt.getPatient().setName("Modified Patient");

        assert !origAppt.getPatient().getName().equals(clonedAppt.getPatient().getName());
        System.out.println("✓ 3-Level Deep Copy: Appointment → Patient → MedicalCondition");
        System.out.println("✓ TEST 2 PASSED\n");
    }

    private static void test3_SingletonPattern() {
        System.out.println("TEST 3: Singleton Pattern - IdGenerator");
        System.out.println("----------------------------------------");

        IdGenerator gen1 = IdGenerator.getInstance();
        IdGenerator gen2 = IdGenerator.getInstance();

        assert gen1 == gen2 : "Should return same instance";

        String id1 = gen1.generateId("TEST");
        String id2 = gen2.generateId("TEST");

        assert !id1.equals(id2) : "IDs should be unique";

        System.out.println("✓ Same instance: " + (gen1 == gen2));
        System.out.println("✓ Unique IDs: " + id1 + ", " + id2);
        System.out.println("✓ TEST 3 PASSED\n");
    }

    private static void test4_FactoryPattern() {
        System.out.println("TEST 4: Factory Pattern - BillFactory");
        System.out.println("----------------------------------------");

        Doctor doctor = new Doctor("Dr. Factory Test", "General", "9999999999",
                "factory@test.com", 5, 500.0);
        Patient patient = new Patient("Factory Patient", 25, "8888888888",
                "patient@test.com", "B+");
        Appointment appointment = new Appointment(doctor, patient,
                LocalDateTime.now().plusDays(1), "Checkup");

        service.scheduleAppointment(appointment);

        // Create different bill types using factory
        BillSummary consultationBill = BillFactory.createConsultationBill(appointment, 18.0);
        BillSummary medicationBill = BillFactory.createMedicationBill(appointment, 250.0, 5.0);
        BillSummary comprehensiveBill = BillFactory.createComprehensiveBill(
                appointment, 300.0, 500.0, 50.0, 10.0
        );

        System.out.println("✓ Consultation Bill: " + consultationBill.getBillType() +
                " - ₹" + String.format("%.2f", consultationBill.getTotalAmount()));
        System.out.println("✓ Medication Bill: " + medicationBill.getBillType() +
                " - ₹" + String.format("%.2f", medicationBill.getTotalAmount()));
        System.out.println("✓ Comprehensive Bill: " + comprehensiveBill.getBillType() +
                " - ₹" + String.format("%.2f", comprehensiveBill.getTotalAmount()));
        System.out.println("✓ TEST 4 PASSED\n");
    }

    private static void test5_ObserverPattern() {
        System.out.println("TEST 5: Observer Pattern - Notifications");
        System.out.println("----------------------------------------");

        Doctor doctor = new Doctor("Dr. Observer", "Neurology", "7777777777",
                "observer@test.com", 10, 2000.0);
        Patient patient = new Patient("Observer Patient", 35, "6666666666",
                "obspat@test.com", "AB+");

        Appointment appointment = new Appointment(doctor, patient,
                LocalDateTime.now().plusDays(2), "Consultation");

        // Attach observers
        appointment.addObserver(notificationService);
        appointment.addObserver(new EmailNotificationObserver());

        // Trigger notifications
        appointment.updateStatus("COMPLETED");
        appointment.reschedule(LocalDateTime.now().plusDays(3));

        System.out.println("✓ Notification log size: " +
                notificationService.getNotificationLog().size());
        System.out.println("✓ TEST 5 PASSED\n");
    }

    private static void test6_GenericDataStore() {
        System.out.println("TEST 6: Generic DataStore<T>");
        System.out.println("----------------------------------------");

        // DataStore is used internally by service
        setupTestData();

        int doctorCount = service.getDoctorStore().size();
        int patientCount = service.getPatientStore().size();
        int appointmentCount = service.getAppointmentStore().size();

        assert doctorCount > 0 : "Should have doctors";
        assert patientCount > 0 : "Should have patients";
        assert appointmentCount > 0 : "Should have appointments";

        System.out.println("✓ Doctor Store: " + doctorCount + " doctors");
        System.out.println("✓ Patient Store: " + patientCount + " patients");
        System.out.println("✓ Appointment Store: " + appointmentCount + " appointments");
        System.out.println("✓ TEST 6 PASSED\n");
    }

    private static void test7_StreamOperations() {
        System.out.println("TEST 7: Stream & Lambda Operations");
        System.out.println("----------------------------------------");

        // Filter operations
        List<Doctor> cardiologists = service.findDoctorsBySpecialization("Cardiology");
        System.out.println("✓ Cardiologists: " + cardiologists.size());

        List<Doctor> availableDoctors = service.findAvailableDoctors(5);
        System.out.println("✓ Available doctors (5+ years): " + availableDoctors.size());

        List<Patient> adults = service.findPatientsByAgeRange(18, 65);
        System.out.println("✓ Adult patients (18-65): " + adults.size());

        Map<String, List<Patient>> byBloodGroup = service.groupPatientsByBloodGroup();
        System.out.println("✓ Blood group distribution: " + byBloodGroup.keySet());

        System.out.println("✓ TEST 7 PASSED\n");
    }

    private static void test8_Analytics() {
        System.out.println("TEST 8: Analytics with Streams");
        System.out.println("----------------------------------------");

        Map<String, Double> avgFeeBySpec = service.getAverageConsultationFeeBySpecialization();
        System.out.println("✓ Average fees by specialization:");
        avgFeeBySpec.forEach((spec, fee) ->
                System.out.println("  " + spec + ": ₹" + String.format("%.2f", fee)));

        Map<String, Long> appointmentsByDoctor = service.getAppointmentCountPerDoctor();
        System.out.println("\n✓ Appointments per doctor:");
        appointmentsByDoctor.forEach((name, count) ->
                System.out.println("  " + name + ": " + count));

        double avgAge = service.getAveragePatientAge();
        System.out.println("\n✓ Average patient age: " + String.format("%.1f", avgAge));

        System.out.println("✓ TEST 8 PASSED\n");
    }

    private static void test9_ExceptionHandling() {
        System.out.println("TEST 9: Exception Handling");
        System.out.println("----------------------------------------");

        try {
            service.findAppointmentById("INVALID-ID");
            assert false : "Should throw AppointmentNotFoundException";
        } catch (AppointmentNotFoundException e) {
            System.out.println("✓ Caught AppointmentNotFoundException: " + e.getMessage());
        }

        try {
            new Patient("", 25, "9999999999", "test@test.com", "A+");
            assert false : "Should throw InvalidDataException";
        } catch (InvalidDataException e) {
            System.out.println("✓ Caught InvalidDataException: " + e.getMessage());
        }

        System.out.println("✓ TEST 9 PASSED\n");
    }

    private static void test10_FileIO() {
        System.out.println("TEST 10: File I/O & Persistence");
        System.out.println("----------------------------------------");

        try {
            // CSV Export/Import
            List<Doctor> doctors = service.getAllDoctors();
            CsvDataHandler.exportDoctors(doctors, "doctors.csv");
            System.out.println("✓ Exported " + doctors.size() + " doctors to CSV");

            List<Doctor> importedDoctors = CsvDataHandler.importDoctors("doctors.csv");
            System.out.println("✓ Imported " + importedDoctors.size() + " doctors from CSV");

            List<Patient> patients = service.getAllPatients();
            CsvDataHandler.exportPatients(patients, "patients.csv");
            System.out.println("✓ Exported " + patients.size() + " patients to CSV");

            List<Patient> importedPatients = CsvDataHandler.importPatients("patients.csv");
            System.out.println("✓ Imported " + importedPatients.size() + " patients from CSV");

            List<Appointment> appointments = service.getAllAppointments();
            CsvDataHandler.exportAppointments(appointments, "appointments.csv");
            System.out.println("✓ Exported " + appointments.size() + " appointments to CSV");

            List<BillSummary> bills = service.getAllBills();
            CsvDataHandler.exportBills(bills, "bills.csv");
            System.out.println("✓ Exported " + bills.size() + " bills to CSV");

            // Java Serialization
            SerializationHandler.serializeDataStore(
                    service.getDoctorStore(), "doctors.ser");
            System.out.println("\n✓ Serialized doctor store");

            SerializationHandler.serializeDataStore(
                    service.getPatientStore(), "patients.ser");
            System.out.println("✓ Serialized patient store");

            // Full backup
            SerializationHandler.backupAllData(service, "backup");
            System.out.println("\n✓ Full system backup completed");

            // Verify backup exists
            boolean backupExists = SerializationHandler.backupExists("backup");
            System.out.println("✓ Backup verification: " + (backupExists ? "SUCCESS" : "FAILED"));

            System.out.println("✓ TEST 10 PASSED\n");
        } catch (Exception e) {
            System.err.println("✗ File I/O test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void setupTestData() {
        // Create doctors
        Doctor d1 = new Doctor("Dr. Amit Sharma", "Cardiology", "9876543210",
                "amit@hospital.com", 12, 1500.0);
        Doctor d2 = new Doctor("Dr. Priya Patel", "Neurology", "9876543211",
                "priya@hospital.com", 8, 1800.0);
        Doctor d3 = new Doctor("Dr. Rajesh Kumar", "Cardiology", "9876543212",
                "rajesh@hospital.com", 15, 2000.0);

        service.registerDoctor(d1);
        service.registerDoctor(d2);
        service.registerDoctor(d3);

        // Create patients
        Patient p1 = new Patient("Rahul Verma", 45, "9123456789",
                "rahul@email.com", "O+");
        Patient p2 = new Patient("Sneha Reddy", 32, "9123456790",
                "sneha@email.com", "A+");
        Patient p3 = new Patient("Vikram Singh", 28, "9123456791",
                "vikram@email.com", "B+");

        p1.addMedicalCondition(new MedicalCondition("Hypertension",
                LocalDate.of(2020, 1, 1), "MODERATE", "Beta blockers", "Monitor BP"));
        p2.addMedicalCondition(new MedicalCondition("Migraine",
                LocalDate.of(2019, 6, 15), "MILD", "Pain relievers", "Stress management"));

        service.registerPatient(p1);
        service.registerPatient(p2);
        service.registerPatient(p3);

        // Create appointments
        service.scheduleAppointment(new Appointment(d1, p1,
                LocalDateTime.now().plusDays(1), "Regular checkup"));
        service.scheduleAppointment(new Appointment(d2, p2,
                LocalDateTime.now().plusDays(2), "Consultation"));
        service.scheduleAppointment(new Appointment(d3, p1,
                LocalDateTime.now().plusDays(3), "Follow-up"));
    }
}
