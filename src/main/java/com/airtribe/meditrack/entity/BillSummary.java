package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable class representing a billing summary.
 *
 * CRITICAL DESIGN FEATURES:
 * - Final class (cannot be extended)
 * - All fields are private final (true immutability)
 * - Builder pattern for flexible construction
 * - No setters, only getters
 * - Thread-safe by design
 * - Auto-calculated total amount
 *
 */
public final class BillSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique bill identifier.
     */
    private final String billId;

    /**
     * Associated appointment ID.
     */
    private final String appointmentId;

    /**
     * Patient's name (denormalized for easy access).
     */
    private final String patientName;

    /**
     * Doctor's name (denormalized for easy access).
     */
    private final String doctorName;

    /**
     * Date when the bill was generated.
     */
    private final LocalDate billDate;

    /**
     * Doctor's consultation fee.
     */
    private final double consultationFee;

    /**
     * Cost of medications prescribed.
     */
    private final double medicationCost;

    /**
     * Charges for tests/procedures.
     */
    private final double testCharges;

    /**
     * Discount applied (if any).
     */
    private final double discount;

    /**
     * Tax percentage applied.
     */
    private final double tax;

    /**
     * Total amount after tax and discount (auto-calculated).
     */
    private final double totalAmount;

    /**
     * Type of bill: CONSULTATION, MEDICATION, or COMPREHENSIVE.
     */
    private final String billType;

    /**
     * Private constructor - use Builder to create instances.
     *
     * @param builder the builder containing all field values
     */
    private BillSummary(Builder builder) {
        this.billId = IdGenerator.getInstance().generateBillId();
        this.appointmentId = builder.appointmentId;
        this.patientName = builder.patientName;
        this.doctorName = builder.doctorName;
        this.billDate = LocalDate.now();
        this.consultationFee = builder.consultationFee;
        this.medicationCost = builder.medicationCost;
        this.testCharges = builder.testCharges;
        this.discount = builder.discount;
        this.tax = builder.tax;
        this.totalAmount = calculateTotal();
        this.billType = builder.billType;
    }

    /**
     * Calculates the total amount including tax and discount.
     *
     * Formula: subtotal = consultationFee + medicationCost + testCharges
     *          afterDiscount = subtotal - discount
     *          total = afterDiscount + (afterDiscount * tax / 100)
     *
     * @return the calculated total amount
     */
    private double calculateTotal() {
        double subtotal = consultationFee + medicationCost + testCharges;
        double afterDiscount = subtotal - discount;
        return afterDiscount + (afterDiscount * tax / 100);
    }

    // Only getters - no setters (immutable design)

    public String getBillId() {
        return billId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public double getMedicationCost() {
        return medicationCost;
    }

    public double getTestCharges() {
        return testCharges;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTax() {
        return tax;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getBillType() {
        return billType;
    }

    /**
     * Builder class for constructing BillSummary instances.
     * Provides a flexible way to create bills with optional parameters.
     *
     * Design Pattern: Builder
     */
    public static class Builder {
        private String appointmentId;
        private String patientName;
        private String doctorName;
        private double consultationFee = 0.0;
        private double medicationCost = 0.0;
        private double testCharges = 0.0;
        private double discount = 0.0;
        private double tax = 0.0;
        private String billType;

        /**
         * Sets the appointment ID.
         *
         * @param id the appointment ID
         * @return this builder
         */
        public Builder appointmentId(String id) {
            this.appointmentId = id;
            return this;
        }

        /**
         * Sets the patient name.
         *
         * @param name the patient name
         * @return this builder
         */
        public Builder patientName(String name) {
            this.patientName = name;
            return this;
        }

        /**
         * Sets the doctor name.
         *
         * @param name the doctor name
         * @return this builder
         */
        public Builder doctorName(String name) {
            this.doctorName = name;
            return this;
        }

        /**
         * Sets the consultation fee.
         *
         * @param fee the consultation fee
         * @return this builder
         */
        public Builder consultationFee(double fee) {
            this.consultationFee = fee;
            return this;
        }

        /**
         * Sets the medication cost.
         *
         * @param cost the medication cost
         * @return this builder
         */
        public Builder medicationCost(double cost) {
            this.medicationCost = cost;
            return this;
        }

        /**
         * Sets the test charges.
         *
         * @param charges the test charges
         * @return this builder
         */
        public Builder testCharges(double charges) {
            this.testCharges = charges;
            return this;
        }

        /**
         * Sets the discount amount.
         *
         * @param discount the discount
         * @return this builder
         */
        public Builder discount(double discount) {
            this.discount = discount;
            return this;
        }

        /**
         * Sets the tax percentage.
         *
         * @param tax the tax percentage
         * @return this builder
         */
        public Builder tax(double tax) {
            this.tax = tax;
            return this;
        }

        /**
         * Sets the bill type.
         *
         * @param type the bill type (CONSULTATION, MEDICATION, COMPREHENSIVE)
         * @return this builder
         */
        public Builder billType(String type) {
            this.billType = type;
            return this;
        }

        /**
         * Builds and returns the BillSummary instance.
         * Validates that all required fields are set.
         *
         * @return a new immutable BillSummary
         * @throws InvalidDataException if required fields are missing
         */
        public BillSummary build() {
            // Validate required fields
            if (appointmentId == null || appointmentId.trim().isEmpty()) {
                throw new InvalidDataException("Appointment ID is required");
            }
            if (patientName == null || patientName.trim().isEmpty()) {
                throw new InvalidDataException("Patient name is required");
            }
            if (doctorName == null || doctorName.trim().isEmpty()) {
                throw new InvalidDataException("Doctor name is required");
            }
            if (billType == null || billType.trim().isEmpty()) {
                throw new InvalidDataException("Bill type is required");
            }

            // Validate ranges
            if (consultationFee < 0 || medicationCost < 0 || testCharges < 0) {
                throw new InvalidDataException("Fees and charges cannot be negative");
            }
            if (discount < 0) {
                throw new InvalidDataException("Discount cannot be negative");
            }
            if (tax < 0 || tax > 100) {
                throw new InvalidDataException("Tax must be between 0 and 100");
            }

            return new BillSummary(this);
        }
    }

    /**
     * Checks equality based on billId.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BillSummary that = (BillSummary) o;
        return Objects.equals(billId, that.billId);
    }

    /**
     * Returns the hash code based on billId.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(billId);
    }

    /**
     * Returns a string representation of this bill summary.
     *
     * @return a formatted string with all bill details
     */
    @Override
    public String toString() {
        return "BillSummary{" +
                "billId='" + billId + '\'' +
                ", appointmentId='" + appointmentId + '\'' +
                ", patientName='" + patientName + '\'' +
                ", doctorName='" + doctorName + '\'' +
                ", billDate=" + billDate +
                ", consultationFee=" + consultationFee +
                ", medicationCost=" + medicationCost +
                ", testCharges=" + testCharges +
                ", discount=" + discount +
                ", tax=" + tax +
                ", totalAmount=" + String.format("%.2f", totalAmount) +
                ", billType='" + billType + '\'' +
                '}';
    }
}
