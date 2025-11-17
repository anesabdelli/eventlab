package com.eventlab.util.payment;

/**
 * Represents the status of a payment.
 */
public enum PaymentStatus {
    pending,
    completed,
    failed,
    refunded;

    /**
     * Returns a label for display.
     */
    public String getLabel() {
        return switch (this) {
            case pending   -> "Pending";
            case completed -> "Paid";
            case failed    -> "Declined";
            case refunded  -> "Refunded";
        };
    }
}