package com.eventlab.exception;

/**
 * Exception type used to signal failures related to reservation operations.
 * <p>
 * Typical scenarios include:
 * <ul>
 *     <li>Insufficient seats available for a given category</li>
 *     <li>Invalid reservation parameters (participants, quantity, category, etc.)</li>
 *     <li>Reservation cancellation failures</li>
 *     <li>Inconsistencies when updating seats after cancellation</li>
 * </ul>
 */
public class ReservationException extends Exception {

    /**
     * Creates a new {@code ReservationException} with the specified detail message.
     *
     * @param message the detail message explaining the reservation failure
     */
    public ReservationException(String message) {
        super(message);
    }

    /**
     * Creates a new {@code ReservationException} with the specified detail message
     * and underlying cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause of the exception
     */
    public ReservationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new {@code ReservationException} related to seat availability.
     * <p>
     * The {@code availableSeats} parameter may be used by callers to build
     * a more user-friendly message, or for logging/diagnostics.
     *
     * @param availableSeats the number of seats currently available when the error occurred
     */
    public ReservationException(Integer availableSeats) {
    }

    /**
     * Factory method for an exception raised when the number of participants
     * is less than or equal to zero.
     *
     * @return a {@code ReservationException} indicating an invalid participants value
     */
    public static ReservationException participantsNotLessZero() {
        return new ReservationException("Participants must be > 0");
    }

    /**
     * Factory method for an exception raised when the quantity
     * is less than or equal to zero.
     *
     * @return a {@code ReservationException} indicating an invalid quantity value
     */
    public static ReservationException quantityNotLessZero() {
        return new ReservationException("Quantity must be > 0");
    }

    /**
     * Factory method for an exception raised when the ticket category identifier
     * is missing or {@code null}.
     *
     * @return a {@code ReservationException} indicating that a ticket category is required
     */
    public static ReservationException CategoryIdCantBeNull() {
        return new ReservationException("Ticket category is required");
    }

    /**
     * Factory method for an exception raised when the ticket category price
     * is missing or invalid.
     *
     * @return a {@code ReservationException} indicating that the category price is required
     */
    public static ReservationException CategoryPriceCantBeNullOrEmpty() {
        return new ReservationException("Category price is required");
    }

    /**
     * Factory method for an exception raised when a ticket category name
     * cannot be found in the system.
     *
     * @return a {@code ReservationException} indicating that the category name was not found
     */
    public static ReservationException CategoryNameNotFound() {
        return new ReservationException("Category name not found");
    }

    /**
     * Factory method for an exception raised when the requested quantity
     * exceeds the number of seats available.
     *
     * @return a {@code ReservationException} indicating that there are not enough seats
     */
    public static ReservationException SeatCantBeLessThanQuantity() {
        return new ReservationException("Not enough seats available.");
    }

    /**
     * Factory method for an exception raised when a booking cancellation
     * operation fails at the persistence or business logic level.
     *
     * @return a {@code ReservationException} indicating that the cancellation failed
     */
    public static ReservationException FailedCancel() {
        return new ReservationException("Failed to cancel booking.");
    }

    /**
     * Factory method for an exception raised when a booking has been cancelled
     * but the system fails to correctly restore the associated seats.
     * <p>
     * This usually indicates a data consistency problem that may require
     * manual intervention or support.
     *
     * @return a {@code ReservationException} indicating that seats were not restored correctly
     */
    public static ReservationException SeatNotRestored() {
        return new ReservationException(
                "Booking cancelled but failed to restore seats. Please contact support."
        );
    }
}
