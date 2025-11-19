package com.eventlab.service;

import com.eventlab.dao.BookingDAO;
import com.eventlab.model.booking.Booking;
import com.eventlab.model.booking.Status;
import com.eventlab.model.category.TicketCategory;

import java.time.LocalDateTime;
import java.util.List;

public class BookingService {

    private BookingDAO bookingDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
    }

    public Booking createBooking(long userId,
                                 long eventId,
                                 TicketCategory category,
                                 int participants,
                                 int quantity) throws Exception {

        if (participants <= 0) throw new Exception("Participants doit être > 0");
        if (quantity <= 0) throw new Exception("Quantité doit être > 0");
        if (category == null || category.getCategoryId() == null) {
            throw new Exception("La catégorie de ticket est obligatoire");
        }
        if (category.getPrice() == null || category.getPrice() <= 0) {
            throw new Exception("Le prix de la catégorie doit être > 0");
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

        return bookingDAO.createBooking(booking);
    }

    public boolean cancelBooking(long bookingId, long userId) throws Exception {
        return bookingDAO.cancelBooking(bookingId, userId);
    }

    public List<Booking> getBookingsByUser(long userId) throws Exception {
        return bookingDAO.findBookingsByUser(userId);
    }

    public boolean confirmBooking(long bookingId) throws Exception {
        return bookingDAO.confirmBooking(bookingId);
    }
}
