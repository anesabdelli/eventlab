package com.eventlab.service;

import com.eventlab.dao.BookingDAO;
import com.eventlab.dao.CategoryDAO;
import com.eventlab.exception.ReservationException;
import com.eventlab.model.booking.Booking;
import com.eventlab.model.booking.Status;
import com.eventlab.model.category.TicketCategory;

import java.time.LocalDateTime;
import java.util.List;

public class BookingService {

    /**
     * Data access object for bookings.
     */
    private BookingDAO bookingDAO;

    /**
     * Data access object for ticket categories.
     */
    private CategoryDAO categoryDAO;

    /**
     * Default constructor.
     * <p>
     * Initializes the service with concrete DAO implementations.
     */
    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Creates a new booking for a given user, event and ticket category.
     * <p>
     * This method:
     * <ul>
     *     <li>Validates all input parameters (participants, quantity, category, price)</li>
     *     <li>Checks that the category exists and has enough available seats</li>
     *     <li>Builds a {@link Booking} instance with status {@link Status#PENDING}</li>
     *     <li>Calculates the total amount (quantity × unit price)</li>
     *     <li>Persists the booking using {@link BookingDAO}</li>
     *     <li>Decrements the available seats for the category via {@link CategoryDAO}</li>
     * </ul>
     *
     * @param userId      ID of the user making the booking
     * @param eventId     ID of the event being booked
     * @param category    ticket category chosen by the user
     * @param participants number of participants (logical count)
     * @param quantity    number of tickets to book
     * @return the newly created {@link Booking} including its generated ID
     * @throws Exception if validation fails, category is missing/invalid,
     *                   insufficient seats, or database operations fail
     */
    public Booking createBooking(long userId,
                                 long eventId,
                                 TicketCategory category,
                                 int participants,
                                 int quantity) throws Exception {

        if (participants <= 0) throw new Exception("Participants must be > 0");
        if (quantity <= 0) throw new Exception("Quantity must be > 0");
        if (category == null || category.getCategoryId() == null) {
            throw new Exception("Ticket category is required");
        }
        if (category.getPrice() == null || category.getPrice() <= 0) {
            throw new Exception("Category price must be > 0");
        }

        // Check if enough seats are available
        TicketCategory currentCategory = categoryDAO.getCategoryById(category.getCategoryId());
        if (currentCategory == null) {
            throw new Exception("Category not found");
        }
        if (currentCategory.getAvailableSeats() < quantity) {
            throw new Exception("Not enough seats available. Available: " + currentCategory.getAvailableSeats());
        }

        int unitPrice = category.getPrice().intValue();

        Booking booking = new Booking(
                LocalDateTime.now(),
                0f,
                Status.PENDING,
                participants,
                quantity,
                unitPrice
        );

        booking.setUserId(userId);
        booking.setEventId(eventId);
        booking.setCategoryId(category.getCategoryId());

        booking.calculateTotalAmount();

        // Create booking and update available seats
        Booking createdBooking = bookingDAO.createBooking(booking);

        // Update available seats
        boolean updated = categoryDAO.updateAvailableSeats(category.getCategoryId(), quantity);
        if (!updated) {
            throw new Exception("Unable to book: insufficient seats");
        }

        return createdBooking;
    }

    /**
     * Cancels a booking for a given user.
     * <p>
     * This method only updates the booking status and cancellation date
     * and does not restore seats to the category.
     *
     * @param bookingId ID of the booking to cancel
     * @param userId    ID of the user requesting the cancellation
     * @return {@code true} if the booking was successfully cancelled; {@code false} otherwise
     * @throws Exception if the underlying DAO operation fails
     */
    public boolean cancelBooking(long bookingId, long userId) throws Exception {
        return bookingDAO.cancelBooking(bookingId, userId);
    }

    /**
     * Cancels a booking and restores the corresponding seats to the ticket category.
     * <p>
     * The method performs the following steps:
     * <ol>
     *     <li>Cancels the booking for the given user and booking ID</li>
     *     <li>If the cancellation is successful, attempts to restore the seats
     *         in the associated ticket category</li>
     *     <li>If seat restoration fails after cancellation, a warning is logged
     *         and a {@link ReservationException} is thrown to indicate an inconsistent state</li>
     * </ol>
     *
     * @param bookingId  the ID of the booking to cancel
     * @param userId     the ID of the user cancelling the booking
     * @param categoryId the ID of the category to which seats should be restored
     * @param quantity   the number of seats to restore
     * @return {@code true} if both the booking cancellation and seat restoration succeeded
     * @throws ReservationException if the booking cannot be cancelled or seats cannot be restored
     * @throws Exception            if a lower-level error occurs in the DAO layer
     */
    public boolean cancelBookingWithRefund(long bookingId,
                                           long userId,
                                           long categoryId,
                                           int quantity)
            throws ReservationException, Exception {
        try {
            // Cancel the booking
            boolean cancelled = bookingDAO.cancelBooking(bookingId, userId);

            if (!cancelled) {
                throw new ReservationException("Failed to cancel booking");
            }

            // Restore the seats to the category
            boolean seatsRestored = categoryDAO.restoreAvailableSeats(categoryId, quantity);

            if (!seatsRestored) {
                // This is a problem - booking is cancelled but seats weren't restored
                System.err.println("WARNING: Booking " + bookingId + " was cancelled but seats were not restored!");
                throw new ReservationException("Booking cancelled but failed to restore seats. Please contact support.");
            }

            return true;

        } catch (ReservationException re) {
            throw re;
        } catch (Exception e) {
            throw new ReservationException("Error cancelling booking: " + e.getMessage());
        }
    }

    /**
     * Retrieves all bookings belonging to a specific user.
     *
     * @param userId ID of the user whose bookings should be fetched
     * @return a list of {@link Booking} entities for the given user,
     *         ordered by booking date (most recent first)
     * @throws Exception if the DAO layer fails to retrieve data
     */
    public List<Booking> getBookingsByUser(long userId) throws Exception {
        return bookingDAO.findBookingsByUser(userId);
    }

    /**
     * Confirms an existing booking.
     * <p>
     * Typically called after a successful payment to move the booking
     * from {@link Status#PENDING} to {@link Status#CONFIRMED}.
     *
     * @param bookingId ID of the booking to confirm
     * @return {@code true} if the booking status was updated successfully; {@code false} otherwise
     * @throws Exception if the DAO operation fails
     */
    public boolean confirmBooking(long bookingId) throws Exception {
        return bookingDAO.confirmBooking(bookingId);
    }
}
