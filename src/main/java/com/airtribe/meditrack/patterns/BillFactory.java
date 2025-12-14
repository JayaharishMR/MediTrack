package com.airtribe.meditrack.patterns;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.BillSummary;

/**
 * Factory class for creating different types of bills.
 * Encapsulates the complexity of BillSummary creation.
 *
 * Design Pattern: Factory
 * Purpose: Provide convenient methods for creating different bill types
 *
 * @author MediTrack Team
 * @version 1.0
 */
public class BillFactory {

    /**
     * Default tax rate (18% GST in India).
     */
    private static final double DEFAULT_TAX_RATE = 18.0;

    /**
     * Private constructor to prevent instantiation.
     * This is a utility class with only static methods.
     */
    private BillFactory() {
        throw new AssertionError("Utility class - do not instantiate");
    }

    /**
     * Creates a consultation-only bill.
     * Includes only the doctor's consultation fee.
     *
     * @param appointment the appointment for which to create the bill
     * @param tax the tax percentage to apply
     * @return a new BillSummary for consultation only
     * @throws InvalidDataException if appointment is null
     */
    public static BillSummary createConsultationBill(Appointment appointment, double tax) {
        validateAppointment(appointment);

        return new BillSummary.Builder()
                .appointmentId(appointment.getAppointmentId())
                .patientName(appointment.getPatient().getName())
                .doctorName(appointment.getDoctor().getName())
                .consultationFee(appointment.getDoctor().getConsultationFee())
                .medicationCost(0.0)
                .testCharges(0.0)
                .discount(0.0)
                .tax(tax)
                .billType("CONSULTATION")
                .build();
    }

    /**
     * Creates a consultation-only bill with default tax rate.
     *
     * @param appointment the appointment for which to create the bill
     * @return a new BillSummary for consultation only
     * @throws InvalidDataException if appointment is null
     */
    public static BillSummary createConsultationBill(Appointment appointment) {
        return createConsultationBill(appointment, DEFAULT_TAX_RATE);
    }

    /**
     * Creates a medication-only bill.
     * Includes only medication costs, no consultation fee.
     *
     * @param appointment the appointment for which to create the bill
     * @param medicationCost the cost of medications
     * @param tax the tax percentage to apply
     * @return a new BillSummary for medication only
     * @throws InvalidDataException if appointment is null or medicationCost is negative
     */
    public static BillSummary createMedicationBill(Appointment appointment,
                                                   double medicationCost,
                                                   double tax) {
        validateAppointment(appointment);

        if (medicationCost < 0) {
            throw new InvalidDataException("Medication cost cannot be negative");
        }

        return new BillSummary.Builder()
                .appointmentId(appointment.getAppointmentId())
                .patientName(appointment.getPatient().getName())
                .doctorName(appointment.getDoctor().getName())
                .consultationFee(0.0)
                .medicationCost(medicationCost)
                .testCharges(0.0)
                .discount(0.0)
                .tax(tax)
                .billType("MEDICATION")
                .build();
    }

    /**
     * Creates a medication-only bill with default tax rate.
     *
     * @param appointment the appointment for which to create the bill
     * @param medicationCost the cost of medications
     * @return a new BillSummary for medication only
     * @throws InvalidDataException if appointment is null or medicationCost is negative
     */
    public static BillSummary createMedicationBill(Appointment appointment, double medicationCost) {
        return createMedicationBill(appointment, medicationCost, DEFAULT_TAX_RATE);
    }

    /**
     * Creates a comprehensive bill with all charges.
     * Includes consultation fee, medication cost, test charges, and discount.
     *
     * @param appointment the appointment for which to create the bill
     * @param medicationCost the cost of medications
     * @param testCharges the cost of tests/procedures
     * @param discount the discount amount
     * @param tax the tax percentage to apply
     * @return a new comprehensive BillSummary
     * @throws InvalidDataException if any validation fails
     */
    public static BillSummary createComprehensiveBill(Appointment appointment,
                                                      double medicationCost,
                                                      double testCharges,
                                                      double discount,
                                                      double tax) {
        validateAppointment(appointment);

        if (medicationCost < 0 || testCharges < 0) {
            throw new InvalidDataException("Medication cost and test charges cannot be negative");
        }

        if (discount < 0) {
            throw new InvalidDataException("Discount cannot be negative");
        }

        double consultationFee = appointment.getDoctor().getConsultationFee();

        return new BillSummary.Builder()
                .appointmentId(appointment.getAppointmentId())
                .patientName(appointment.getPatient().getName())
                .doctorName(appointment.getDoctor().getName())
                .consultationFee(consultationFee)
                .medicationCost(medicationCost)
                .testCharges(testCharges)
                .discount(discount)
                .tax(tax)
                .billType("COMPREHENSIVE")
                .build();
    }

    /**
     * Creates a comprehensive bill with default tax rate.
     *
     * @param appointment the appointment for which to create the bill
     * @param medicationCost the cost of medications
     * @param testCharges the cost of tests/procedures
     * @param discount the discount amount
     * @return a new comprehensive BillSummary
     * @throws InvalidDataException if any validation fails
     */
    public static BillSummary createComprehensiveBill(Appointment appointment,
                                                      double medicationCost,
                                                      double testCharges,
                                                      double discount) {
        return createComprehensiveBill(appointment, medicationCost, testCharges, discount, DEFAULT_TAX_RATE);
    }

    /**
     * Creates a custom bill with all parameters specified.
     * Maximum flexibility for creating any type of bill.
     *
     * @param appointment the appointment for which to create the bill
     * @param consultationFee custom consultation fee (overrides doctor's fee)
     * @param medicationCost the cost of medications
     * @param testCharges the cost of tests/procedures
     * @param discount the discount amount
     * @param tax the tax percentage to apply
     * @param billType custom bill type description
     * @return a new custom BillSummary
     * @throws InvalidDataException if any validation fails
     */
    public static BillSummary createCustomBill(Appointment appointment,
                                               double consultationFee,
                                               double medicationCost,
                                               double testCharges,
                                               double discount,
                                               double tax,
                                               String billType) {
        validateAppointment(appointment);

        return new BillSummary.Builder()
                .appointmentId(appointment.getAppointmentId())
                .patientName(appointment.getPatient().getName())
                .doctorName(appointment.getDoctor().getName())
                .consultationFee(consultationFee)
                .medicationCost(medicationCost)
                .testCharges(testCharges)
                .discount(discount)
                .tax(tax)
                .billType(billType != null ? billType : "CUSTOM")
                .build();
    }

    /**
     * Validates that the appointment is not null.
     *
     * @param appointment the appointment to validate
     * @throws InvalidDataException if appointment is null
     */
    private static void validateAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new InvalidDataException("Appointment cannot be null");
        }
    }
}
