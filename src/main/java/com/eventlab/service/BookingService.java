package com.eventlab.service;

import com.eventlab.dao.BookingDAO;
import com.eventlab.model.booking.Booking;
import com.eventlab.model.booking.Status;

import java.time.LocalDateTime;
import java.util.List;

public class BookingService {

    private BookingDAO bookingDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
    }

    public Booking createBooking(long userId, long eventId, long categoryId,
                                 int participants, int quantity, int unitPrice) throws Exception {

        if (participants <= 0) throw new Exception("Participants doit être > 0");
        if (quantity <= 0) throw new Exception("Quantité doit être > 0");
        if (unitPrice <= 0) throw new Exception("Unit price doit être > 0");

        Booking booking = new Booking(
                LocalDateTime.now(),
                0f,
                Status.PENDING,
                participants,
                quantity,
                unitPrice
        );

        booking.calculateTotalAmount();
        booking.setUserId(userId);
        booking.setEventId(eventId);
        booking.setCategoryId(categoryId);

        return bookingDAO.createBooking(booking);
    }

    public boolean cancelBooking(long bookingId, long userId) throws Exception {
        return bookingDAO.CancelBooking(bookingId, userId);
    }

    public List<Booking> getBookingsByUser(long userId) throws Exception {
        return bookingDAO.findBookingsByUser(userId);
    }
}
