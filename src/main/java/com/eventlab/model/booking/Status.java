package com.eventlab.model.booking;

public enum Status {
    PENDING,
    CONFIRMED,
    CANCELLED,
    FAILED;

    public String getBookingStatus() {
        return switch (this) {
            case PENDING   -> "Pending";
            case CONFIRMED -> "Confirmed";
            case CANCELLED -> "Cancelled";
            case FAILED  -> "Failed";
        };
    }
}
