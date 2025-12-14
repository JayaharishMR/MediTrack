package com.airtribe.meditrack.io;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.*;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles CSV export and import operations for MediTrack entities.
 * Uses try-with-resources for proper resource management.
 *
 * Demonstrates:
 * - Try-with-resources pattern
 * - String.split() for CSV parsing
 * - File I/O with BufferedReader/BufferedWriter
 * - CSV escaping and unescaping
 *
 * @author MediTrack Team
 * @version 1.0
 */
public class CsvDataHandler {

    private static final String DELIMITER = ",";
    private static final String QUOTE = "\"";

    /**
     * Exports doctors to a CSV file.
     * Uses try-with-resources for automatic resource cleanup.
     *
     * @param doctors list of doctors to export
     * @param filePath path to the CSV file
     * @throws IOException if file operations fail
     */
    public static void exportDoctors(List<Doctor> doctors, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write header
            writer.write("DoctorID,Name,Specialization,Contact,Email,Experience,Fee,Available");
            writer.newLine();

            // Write data
            for (Doctor doctor : doctors) {
                writer.write(String.join(DELIMITER,
                        doctor.getDoctorId(),
                        escapeCsv(doctor.getName()),
                        escapeCsv(doctor.getSpecializationName()),
                        doctor.getContactNumber(),
                        doctor.getEmail(),
                        String.valueOf(doctor.getYearsOfExperience()),
                        String.valueOf(doctor.getConsultationFee()),
                        String.valueOf(doctor.isAvailable())
                ));
                writer.newLine();
            }
        }
    }

    /**
     * Imports doctors from a CSV file.
     *
     * @param filePath path to the CSV file
     * @return list of imported doctors
     * @throws IOException if file operations fail
     */
    public static List<Doctor> importDoctors(String filePath) throws IOException {
        List<Doctor> doctors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 8) {
                    try {
                        Doctor doctor = new Doctor(
                                unescapeCsv(fields[1]),  // name
                                unescapeCsv(fields[2]),  // specialization
                                fields[3],                // contact
                                fields[4],                // email
                                Integer.parseInt(fields[5]),  // experience
                                Double.parseDouble(fields[6])  // fee
                        );
                        doctor.setAvailable(Boolean.parseBoolean(fields[7]));
                        doctors.add(doctor);
                    } catch (InvalidDataException | NumberFormatException e) {
                        System.err.println("Skipping invalid doctor record: " + line);
                    }
                }
            }
        }

        return doctors;
    }

    /**
     * Exports patients to a CSV file.
     * Medical history is serialized as a JSON-like format.
     *
     * @param patients list of patients to export
     * @param filePath path to the CSV file
     * @throws IOException if file operations fail
     */
    public static void exportPatients(List<Patient> patients, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("PatientID,Name,Age,Contact,Email,BloodGroup,MedicalHistoryCount");
            writer.newLine();

            for (Patient patient : patients) {
                writer.write(String.join(DELIMITER,
                        patient.getPatientId(),
                        escapeCsv(patient.getName()),
                        String.valueOf(patient.getAge()),
                        patient.getContactNumber(),
                        patient.getEmail(),
                        patient.getBloodGroup(),
                        String.valueOf(patient.getMedicalHistory().size())
                ));
                writer.newLine();
            }
        }
    }

    /**
     * Imports patients from a CSV file.
     * Note: Medical history is not imported from basic CSV (would need extended format).
     *
     * @param filePath path to the CSV file
     * @return list of imported patients
     * @throws IOException if file operations fail
     */
    public static List<Patient> importPatients(String filePath) throws IOException {
        List<Patient> patients = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {
                String[] fields = parseCsvLine(line);
                if (fields.length >= 6) {
                    try {
                        Patient patient = new Patient(
                                unescapeCsv(fields[1]),  // name
                                Integer.parseInt(fields[2]),  // age
                                fields[3],                // contact
                                fields[4],                // email
                                fields[5]                 // bloodGroup
                        );
                        patients.add(patient);
                    } catch (InvalidDataException | NumberFormatException e) {
                        System.err.println("Skipping invalid patient record: " + line);
                    }
                }
            }
        }

        return patients;
    }

    /**
     * Exports appointments to a CSV file.
     * Stores doctor and patient IDs (references) rather than full objects.
     *
     * @param appointments list of appointments to export
     * @param filePath path to the CSV file
     * @throws IOException if file operations fail
     */
    public static void exportAppointments(List<Appointment> appointments, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("AppointmentID,DoctorID,PatientID,DateTime,Status,Purpose,Notes");
            writer.newLine();

            for (Appointment appt : appointments) {
                writer.write(String.join(DELIMITER,
                        appt.getAppointmentId(),
                        appt.getDoctor().getDoctorId(),
                        appt.getPatient().getPatientId(),
                        appt.getAppointmentDateTime().toString(),
                        appt.getStatus(),
                        escapeCsv(appt.getPurpose()),
                        escapeCsv(appt.getNotes())
                ));
                writer.newLine();
            }
        }
    }

    /**
     * Exports bills to a CSV file.
     *
     * @param bills list of bills to export
     * @param filePath path to the CSV file
     * @throws IOException if file operations fail
     */
    public static void exportBills(List<BillSummary> bills, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("BillID,AppointmentID,PatientName,DoctorName,BillDate," +
                    "ConsultationFee,MedicationCost,TestCharges,Discount,Tax,TotalAmount,BillType");
            writer.newLine();

            for (BillSummary bill : bills) {
                writer.write(String.join(DELIMITER,
                        bill.getBillId(),
                        bill.getAppointmentId(),
                        escapeCsv(bill.getPatientName()),
                        escapeCsv(bill.getDoctorName()),
                        bill.getBillDate().toString(),
                        String.valueOf(bill.getConsultationFee()),
                        String.valueOf(bill.getMedicationCost()),
                        String.valueOf(bill.getTestCharges()),
                        String.valueOf(bill.getDiscount()),
                        String.valueOf(bill.getTax()),
                        String.valueOf(bill.getTotalAmount()),
                        bill.getBillType()
                ));
                writer.newLine();
            }
        }
    }

    /**
     * Escapes a CSV field value.
     * Wraps in quotes if it contains delimiter, quotes, or newlines.
     *
     * @param value the value to escape
     * @return escaped value
     */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(DELIMITER) || value.contains(QUOTE) || value.contains("\n")) {
            return QUOTE + value.replace(QUOTE, QUOTE + QUOTE) + QUOTE;
        }
        return value;
    }

    /**
     * Unescapes a CSV field value.
     *
     * @param value the value to unescape
     * @return unescaped value
     */
    private static String unescapeCsv(String value) {
        if (value.startsWith(QUOTE) && value.endsWith(QUOTE)) {
            return value.substring(1, value.length() - 1).replace(QUOTE + QUOTE, QUOTE);
        }
        return value;
    }

    /**
     * Parses a CSV line into fields.
     * Handles quoted fields containing delimiters.
     *
     * @param line the CSV line to parse
     * @return array of field values
     */
    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());

        return fields.toArray(new String[0]);
    }
}
