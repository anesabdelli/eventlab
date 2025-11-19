package com.eventlab.util.payment;

/**
 * Represents the status of a payment.
 */
public enum PaymentStatus {
    Pending,
    Paid,
    Failed,
    Refunded;

    /**
     * Returns a label for display.
     */
    public String getLabel() {
        return switch (this) {
            case Pending   -> "Pending";
            case Paid -> "Paid";
            case Failed    -> "Declined";
            case Refunded  -> "Refunded";
        };
    }
}