package com.airtribe.meditrack;

import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.patterns.*;
import com.airtribe.meditrack.service.MediTrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main Spring Boot application class for MediTrack - Clinic & Appointment Management System.
 * Provides both REST API and optional console interface.
 *
 * - REST API runs on http://localhost:8080
 * - Pass --console argument to run the console interface
 *
 * @author MediTrack Team
 * @version 1.0
 */
@SpringBootApplication
public class Main implements CommandLineRunner {

    @Autowired
    private MediTrackService service;

    @Autowired
    private ApplicationContext context;

    private static final Scanner scanner = new Scanner(System.in);
    private static final NotificationService notificationService = new NotificationService();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("==========================================");
        System.out.println("  MediTrack - Clinic Management System");
        System.out.println("==========================================");
        System.out.println("REST API running on http://localhost:8080");
        System.out.println();

        // Load sample data
        loadSampleData();

        // Check if console mode is requested
        boolean consoleMode = false;
        for (String arg : args) {
            if ("--console".equals(arg)) {
                consoleMode = true;
                break;
            }
        }

        if (consoleMode) {
            runConsoleInterface();
        } else {
            System.out.println("API Endpoints available:");
            System.out.println("  - GET    /api/doctors");
            System.out.println("  - POST   /api/doctors");
            System.out.println("  - GET    /api/patients");
            System.out.println("  - POST   /api/patients");
            System.out.println("  - GET    /api/appointments");
            System.out.println("  - POST   /api/appointments");
            System.out.println("  - GET    /api/bills");
            System.out.println("  - POST   /api/bills/consultation/{appointmentId}");
            System.out.println();
            System.out.println("Run with --console argument for interactive console mode");
            System.out.println("Press Ctrl+C to stop the server");
        }
    }

    private void runConsoleInterface() {
        boolean running = true;
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        registerDoctor();
                        break;
                    case "2":
                        registerPatient();
                        break;
                    case "3":
                        scheduleAppointment();
                        break;
                    case "4":
                        viewAppointments();
                        break;
                    case "5":
                        generateBill();
                        break;
                    case "6":
                        viewAnalytics();
                        break;
                    case "7":
                        viewAllDoctors();
                        break;
                    case "8":
                        viewAllPatients();
                        break;
                    case "9":
                        searchDoctors();
                        break;
                    case "10":
                        viewNotifications();
                        break;
                    case "0":
                        System.out.println("\nThank you for using MediTrack!");
                        running = false;
                        break;
                    default:
                        System.out.println("\nInvalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.err.println("\nError: " + e.getMessage());
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private void displayMenu() {
        System.out.println("\n========== Main Menu ==========");
        System.out.println("1.  Register Doctor");
        System.out.println("2.  Register Patient");
        System.out.println("3.  Schedule Appointment");
        System.out.println("4.  View Appointments");
        System.out.println("5.  Generate Bill");
        System.out.println("6.  View Analytics");
        System.out.println("7.  View All Doctors");
        System.out.println("8.  View All Patients");
        System.out.println("9.  Search Doctors");
        System.out.println("10. View Notifications");
        System.out.println("0.  Exit");
        System.out.print("\nEnter your choice: ");
    }

    private void registerDoctor() {
        System.out.println("\n--- Register New Doctor ---");

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Specialization: ");
        String specialization = scanner.nextLine().trim();

        System.out.print("Contact (10 digits): ");
        String contact = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Years of Experience: ");
        int experience = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Consultation Fee (₹): ");
        double fee = Double.parseDouble(scanner.nextLine().trim());

        try {
            Doctor doctor = new Doctor(name, specialization, contact, email, experience, fee);
            service.registerDoctor(doctor);
            System.out.println("\n✓ Doctor registered successfully!");
            System.out.println("  Doctor ID: " + doctor.getDoctorId());
        } catch (InvalidDataException e) {
            System.err.println("✗ Registration failed: " + e.getMessage());
        }
    }

    private void registerPatient() {
        System.out.println("\n--- Register New Patient ---");

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Contact (10 digits): ");
        String contact = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-, UNKNOWN): ");
        String bloodGroup = scanner.nextLine().trim();

        try {
            Patient patient = new Patient(name, age, contact, email, bloodGroup);

            // Add medical history
            System.out.print("\nAdd medical conditions? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                addMedicalHistory(patient);
            }

            service.registerPatient(patient);
            System.out.println("\n✓ Patient registered successfully!");
            System.out.println("  Patient ID: " + patient.getPatientId());
        } catch (InvalidDataException e) {
            System.err.println("✗ Registration failed: " + e.getMessage());
        }
    }

    private void addMedicalHistory(Patient patient) {
        while (true) {
            System.out.print("Condition name (or 'done' to finish): ");
            String condition = scanner.nextLine().trim();
            if (condition.equalsIgnoreCase("done")) break;

            System.out.print("Diagnosis date (yyyy-mm-dd): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim(), DATE_FORMATTER);

            System.out.print("Severity (MILD/MODERATE/SEVERE): ");
            String severity = scanner.nextLine().trim();

            System.out.print("Treatment: ");
            String treatment = scanner.nextLine().trim();

            System.out.print("Notes: ");
            String notes = scanner.nextLine().trim();

            patient.addMedicalCondition(new MedicalCondition(
                    condition, date, severity, treatment, notes
            ));
            System.out.println("✓ Medical condition added");
        }
    }

    private void scheduleAppointment() {
        System.out.println("\n--- Schedule Appointment ---");

        // List doctors
        List<Doctor> doctors = service.getAllDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No doctors available. Please register doctors first.");
            return;
        }

        System.out.println("\nAvailable Doctors:");
        for (int i = 0; i < doctors.size(); i++) {
            Doctor d = doctors.get(i);
            System.out.printf("%d. %s (%s) - ₹%.2f\n",
                    i + 1, d.getName(), d.getSpecialization(), d.getConsultationFee());
        }

        System.out.print("\nSelect doctor (1-" + doctors.size() + "): ");
        int docIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        Doctor doctor = doctors.get(docIndex);

        // List patients
        List<Patient> patients = service.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients available. Please register patients first.");
            return;
        }

        System.out.println("\nRegistered Patients:");
        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            System.out.printf("%d. %s (%d years, %s)\n",
                    i + 1, p.getName(), p.getAge(), p.getBloodGroup());
        }

        System.out.print("\nSelect patient (1-" + patients.size() + "): ");
        int patIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        Patient patient = patients.get(patIndex);

        System.out.print("\nAppointment date/time (yyyy-MM-dd HH:mm): ");
        LocalDateTime dateTime = LocalDateTime.parse(scanner.nextLine().trim(), DATETIME_FORMATTER);

        System.out.print("Purpose: ");
        String purpose = scanner.nextLine().trim();

        try {
            Appointment appointment = new Appointment(doctor, patient, dateTime, purpose);
            appointment.addObserver(notificationService);
            appointment.addObserver(new EmailNotificationObserver());

            service.scheduleAppointment(appointment);
            System.out.println("\n✓ Appointment scheduled successfully!");
            System.out.println("  Appointment ID: " + appointment.getAppointmentId());
        } catch (InvalidDataException e) {
            System.err.println("✗ Scheduling failed: " + e.getMessage());
        }
    }

    private void viewAppointments() {
        System.out.println("\n--- View Appointments ---");
        System.out.println("1. All Appointments");
        System.out.println("2. By Doctor");
        System.out.println("3. By Patient");
        System.out.println("4. By Status");
        System.out.print("\nChoice: ");

        String choice = scanner.nextLine().trim();
        List<Appointment> appointments;

        switch (choice) {
            case "1":
                appointments = service.getAllAppointments();
                break;
            case "2":
                System.out.print("Enter Doctor ID: ");
                String docId = scanner.nextLine().trim();
                appointments = service.findAppointmentsByDoctor(docId);
                break;
            case "3":
                System.out.print("Enter Patient ID: ");
                String patId = scanner.nextLine().trim();
                appointments = service.findAppointmentsByPatient(patId);
                break;
            case "4":
                System.out.print("Enter Status (SCHEDULED/COMPLETED/CANCELLED): ");
                String status = scanner.nextLine().trim();
                appointments = service.findAppointmentsByStatus(status);
                break;
            default:
                System.out.println("Invalid choice");
                return;
        }

        if (appointments.isEmpty()) {
            System.out.println("\nNo appointments found.");
        } else {
            System.out.println("\nFound " + appointments.size() + " appointment(s):\n");
            appointments.forEach(System.out::println);
        }
    }

    private void generateBill() {
        System.out.println("\n--- Generate Bill ---");

        System.out.print("Enter Appointment ID: ");
        String apptId = scanner.nextLine().trim();

        try {
            Appointment appointment = service.findAppointmentById(apptId);

            System.out.println("\n1. Consultation Only");
            System.out.println("2. Medication Only");
            System.out.println("3. Comprehensive");
            System.out.print("\nBill Type: ");
            String type = scanner.nextLine().trim();

            BillSummary bill;
            switch (type) {
                case "1":
                    bill = BillFactory.createConsultationBill(appointment);
                    break;
                case "2":
                    System.out.print("Medication cost: ₹");
                    double medCost = Double.parseDouble(scanner.nextLine().trim());
                    bill = BillFactory.createMedicationBill(appointment, medCost);
                    break;
                case "3":
                    System.out.print("Medication cost: ₹");
                    double medC = Double.parseDouble(scanner.nextLine().trim());
                    System.out.print("Test charges: ₹");
                    double testC = Double.parseDouble(scanner.nextLine().trim());
                    System.out.print("Discount: ₹");
                    double disc = Double.parseDouble(scanner.nextLine().trim());
                    bill = BillFactory.createComprehensiveBill(appointment, medC, testC, disc);
                    break;
                default:
                    System.out.println("Invalid type");
                    return;
            }

            service.generateBill(bill);
            System.out.println("\n✓ Bill generated successfully!");
            System.out.println(bill);
        } catch (AppointmentNotFoundException e) {
            System.err.println("✗ " + e.getMessage());
        }
    }

    private void viewAnalytics() {
        System.out.println("\n--- System Analytics ---\n");

        Map<String, Double> avgFees = service.getAverageConsultationFeeBySpecialization();
        System.out.println("Average Consultation Fee by Specialization:");
        avgFees.forEach((spec, fee) ->
                System.out.printf("  %s: ₹%.2f\n", spec, fee));

        System.out.println("\nAppointment Count per Doctor:");
        service.getAppointmentCountPerDoctor().forEach((name, count) ->
                System.out.printf("  %s: %d\n", name, count));

        System.out.printf("\nAverage Patient Age: %.1f years\n", service.getAveragePatientAge());

        System.out.printf("\nTotal Revenue: ₹%.2f\n", service.getTotalRevenue());

        Map<String, List<Patient>> byBloodGroup = service.groupPatientsByBloodGroup();
        System.out.println("\nPatients by Blood Group:");
        byBloodGroup.forEach((group, patients) ->
                System.out.printf("  %s: %d patients\n", group, patients.size()));
    }

    private void viewAllDoctors() {
        List<Doctor> doctors = service.getAllDoctors();
        System.out.println("\n--- Registered Doctors (" + doctors.size() + ") ---\n");
        doctors.forEach(System.out::println);
    }

    private void viewAllPatients() {
        List<Patient> patients = service.getAllPatients();
        System.out.println("\n--- Registered Patients (" + patients.size() + ") ---\n");
        patients.forEach(System.out::println);
    }

    private void searchDoctors() {
        System.out.println("\n--- Search Doctors ---");
        System.out.println("1. By Specialization");
        System.out.println("2. By Fee Range");
        System.out.println("3. Available Doctors (5+ years exp)");
        System.out.print("\nChoice: ");

        String choice = scanner.nextLine().trim();
        List<Doctor> results;

        switch (choice) {
            case "1":
                System.out.print("Specialization: ");
                String spec = scanner.nextLine().trim();
                results = service.findDoctorsBySpecialization(spec);
                break;
            case "2":
                System.out.print("Min fee: ₹");
                double min = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Max fee: ₹");
                double max = Double.parseDouble(scanner.nextLine().trim());
                results = service.findDoctorsByFeeRange(min, max);
                break;
            case "3":
                results = service.findAvailableDoctors(5);
                break;
            default:
                System.out.println("Invalid choice");
                return;
        }

        System.out.println("\nFound " + results.size() + " doctor(s):\n");
        results.forEach(System.out::println);
    }

    private void viewNotifications() {
        System.out.println("\n--- Notification Log ---\n");
        notificationService.printAllNotifications();
    }

    private void loadSampleData() {
        // Sample doctors
        service.registerDoctor(new Doctor("Dr. Amit Sharma", "Cardiology",
                "9876543210", "amit@hospital.com", 12, 1500.0));
        service.registerDoctor(new Doctor("Dr. Priya Patel", "Neurology",
                "9876543211", "priya@hospital.com", 8, 1800.0));
        service.registerDoctor(new Doctor("Dr. Rajesh Kumar", "Pediatrics",
                "9876543212", "rajesh@hospital.com", 15, 1200.0));

        // Sample patients
        Patient p1 = new Patient("Rahul Verma", 45, "9123456789",
                "rahul@email.com", "O+");
        p1.addMedicalCondition(new MedicalCondition("Hypertension",
                LocalDate.of(2020, 1, 1), "MODERATE", "Beta blockers", "Monitor BP"));
        service.registerPatient(p1);

        service.registerPatient(new Patient("Sneha Reddy", 32, "9123456790",
                "sneha@email.com", "A+"));
        service.registerPatient(new Patient("Vikram Singh", 28, "9123456791",
                "vikram@email.com", "B+"));

        System.out.println("Sample data loaded: 3 doctors, 3 patients\n");
    }
}
