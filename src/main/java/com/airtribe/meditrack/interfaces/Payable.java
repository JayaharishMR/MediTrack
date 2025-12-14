package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.constants.Constants;

/**
 * Interface for entities that represent payment or billing information.
 *
 * <p>This interface provides a contract for payable entities (Bill, BillSummary)
 * and includes default methods for common payment calculations.</p>
 *
 * <p><strong>Design Decision:</strong> Uses default methods (Java 8+) to provide
 * standard billing calculations while allowing implementations to override if needed.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public interface Payable {

    /**
     * Gets the total amount payable (including all charges, taxes, and discounts).
     *
     * @return the total amount
     */
    double getTotalAmount();

    /**
     * Gets the tax percentage applied to this payment.
     *
     * @return the tax percentage (e.g., 18.0 for 18%)
     */
    double getTax();

    /**
     * Gets the discount amount applied to this payment.
     *
     * @return the discount amount
     */
    double getDiscount();

    /**
     * Default method to calculate the amount before tax is applied.
     *
     * <p>Formula: totalAmount / (1 + tax/100)</p>
     *
     * <p>Example: If total is ₹1180 with 18% tax, pre-tax amount is ₹1000</p>
     *
     * @return the amount before tax
     */
    default double getAmountBeforeTax() {
        double totalWithTax = getTotalAmount();
        double taxMultiplier = 1 + (getTax() / 100);

        if (taxMultiplier <= 0) {
            return totalWithTax; // Avoid division by zero or negative
        }

        return totalWithTax / taxMultiplier;
    }

    /**
     * Default method to calculate the tax amount.
     *
     * <p>Formula: totalAmount - amountBeforeTax</p>
     *
     * @return the tax amount
     */
    default double getTaxAmount() {
        return getTotalAmount() - getAmountBeforeTax();
    }

    /**
     * Default method to calculate the subtotal (before tax and discount).
     *
     * <p>Formula: amountBeforeTax + discount</p>
     *
     * @return the subtotal amount
     */
    default double getSubtotal() {
        return getAmountBeforeTax() + getDiscount();
    }

    /**
     * Default method to calculate the discount percentage.
     *
     * <p>Formula: (discount / subtotal) * 100</p>
     *
     * @return discount as percentage of subtotal, or 0.0 if subtotal is zero
     */
    default double getDiscountPercentage() {
        double subtotal = getSubtotal();

        if (subtotal == 0) {
            return 0.0;
        }

        return (getDiscount() / subtotal) * 100;
    }

    /**
     * Default method to format the total amount as currency string.
     *
     * <p>Format: ₹1,234.56</p>
     *
     * @return formatted currency string
     */
    default String formatAmount() {
        return String.format(Constants.CURRENCY_FORMAT, getTotalAmount());
    }

    /**
     * Default method to format the tax amount as currency string.
     *
     * @return formatted tax amount
     */
    default String formatTaxAmount() {
        return String.format(Constants.CURRENCY_FORMAT, getTaxAmount());
    }

    /**
     * Default method to format the discount as currency string.
     *
     * @return formatted discount amount
     */
    default String formatDiscount() {
        return String.format(Constants.CURRENCY_FORMAT, getDiscount());
    }

    /**
     * Default method to format the subtotal as currency string.
     *
     * @return formatted subtotal amount
     */
    default String formatSubtotal() {
        return String.format(Constants.CURRENCY_FORMAT, getSubtotal());
    }

    /**
     * Default method to get a detailed breakdown of the payment.
     *
     * <p>Returns a multi-line string with all components of the bill.</p>
     *
     * @return detailed payment breakdown
     */
    default String getPaymentBreakdown() {
        return String.format(
            "Subtotal:  %s%n" +
            "Discount:  -%s (%.2f%%)%n" +
            "After Discount: %s%n" +
            "Tax:       +%s (%.2f%%)%n" +
            "Total:     %s",
            formatSubtotal(),
            formatDiscount(),
            getDiscountPercentage(),
            String.format(Constants.CURRENCY_FORMAT, getAmountBeforeTax()),
            formatTaxAmount(),
            getTax(),
            formatAmount()
        );
    }

    /**
     * Default method to check if a discount was applied.
     *
     * @return true if discount is greater than zero
     */
    default boolean hasDiscount() {
        return getDiscount() > 0;
    }

    /**
     * Default method to check if tax was applied.
     *
     * @return true if tax is greater than zero
     */
    default boolean hasTax() {
        return getTax() > 0 && getTaxAmount() > 0;
    }

    /**
     * Default method to calculate the amount saved through discount.
     *
     * @return the discount amount (same as getDiscount())
     */
    default double getAmountSaved() {
        return getDiscount();
    }

    /**
     * Default method to calculate the effective rate (percentage of subtotal paid).
     *
     * <p>Example: If subtotal is ₹100 and discount is ₹20, effective rate is 80%</p>
     *
     * @return effective payment rate as percentage
     */
    default double getEffectiveRate() {
        double subtotal = getSubtotal();

        if (subtotal == 0) {
            return 100.0;
        }

        return ((subtotal - getDiscount()) / subtotal) * 100;
    }

    /**
     * Default method to compare amounts (for sorting).
     *
     * @param other the other Payable to compare with
     * @return negative if this amount is less, positive if greater, zero if equal
     */
    default int compareAmount(Payable other) {
        if (other == null) {
            return 1;
        }

        return Double.compare(getTotalAmount(), other.getTotalAmount());
    }

    /**
     * Default method to check if this payment amount is zero or negative.
     *
     * @return true if total amount is zero or less
     */
    default boolean isZeroOrNegative() {
        return getTotalAmount() <= 0;
    }

    /**
     * Default method to check if this payment amount is positive.
     *
     * @return true if total amount is greater than zero
     */
    default boolean isPositive() {
        return getTotalAmount() > 0;
    }

    /**
     * Default method to round the total amount to two decimal places.
     *
     * @return rounded total amount
     */
    default double getRoundedAmount() {
        return Math.round(getTotalAmount() * 100.0) / 100.0;
    }

    /**
     * Default method to get a simple summary string.
     *
     * @return summary like "Total: ₹1,234.56 (includes ₹180.00 tax)"
     */
    default String getSummary() {
        if (hasTax()) {
            return String.format("Total: %s (includes %s tax)",
                formatAmount(), formatTaxAmount());
        } else {
            return String.format("Total: %s", formatAmount());
        }
    }
}
