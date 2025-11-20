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

    private BookingDAO bookingDAO;
    private CategoryDAO categoryDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.categoryDAO = new CategoryDAO();
    }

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

    public boolean cancelBooking(long bookingId, long userId) throws Exception {
        return bookingDAO.cancelBooking(bookingId, userId);
    }

    /**
     * Cancels a booking and restores the seats to the category
     * @param bookingId The ID of the booking to cancel
     * @param userId The ID of the user cancelling the booking
     * @param categoryId The category ID to restore seats to
     * @param quantity The number of seats to restore
     * @return true if cancellation was successful
     * @throws ReservationException if cancellation fails
     */
    public boolean cancelBookingWithRefund(long bookingId, long userId, long categoryId, int quantity) 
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

    public List<Booking> getBookingsByUser(long userId) throws Exception {
        return bookingDAO.findBookingsByUser(userId);
    }

    public boolean confirmBooking(long bookingId) throws Exception {
        return bookingDAO.confirmBooking(bookingId);
    }
}
