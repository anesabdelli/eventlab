package com.eventlab.service;

import com.eventlab.dao.PaymentDAO;
import com.eventlab.exception.PaymentException;
import com.eventlab.model.payment.Payment;
import com.eventlab.util.payment.CardValidator;
import com.eventlab.util.payment.PaymentStatus;

import java.math.BigDecimal;

/**
 * Service that processes simulated payments.
 * Called from JavaFX controller
 */
public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final BookingService bookingService = new BookingService();

    /**
     * Processes a payment with full card validation.
     *
     * @param reservationId   the reservation to pay
     * @param amount          total amount to charge
     * @param cardNumber      16-digit card number (with or without spaces)
     * @return the created Payment object
     * @throws PaymentException if payment is declined or invalid
     */
    public Payment processPayment(long reservationId, BigDecimal amount, String cardNumber)
            throws PaymentException {

        // 0. Prevent double payment
        try {
            Payment lastPayment = paymentDAO.findLatestByReservationId(reservationId);
            if (lastPayment != null && lastPayment.getPaymentStatus() == PaymentStatus.Paid) {
                throw new PaymentException("This reservation is already paid.");
            }
        } catch (Exception e) {
            throw new PaymentException(e.getMessage());
        }

        // 1. Validate card
        if (!CardValidator.isValidAndAccepted(cardNumber)) {
            throw new PaymentException("Payment declined: invalid or blocked card");
        }

        // 2. Create payment object
        Payment payment = new Payment(reservationId, amount);
        payment.setPaymentStatus(PaymentStatus.Paid);

        // 3. Save to database
        try {
            return paymentDAO.create(payment);
        } catch (Exception e) {
            throw new PaymentException("Database error: " + e.getMessage());
        }

//        try {
//            Payment savedPayment = paymentDAO.create(payment);
//
//            try {
//                bookingService.confirmBooking(reservationId);
//            } catch (Exception e) {
//                System.err.println("Failed to confirm booking after payment: " + e.getMessage());
//            }
//
//            return savedPayment;
//
//        } catch (Exception e) {
//            throw new PaymentException("Database error: " + e.getMessage());
//        }
    }

    /**
     * Gets the latest payment for a reservation.
     */
    public Payment getPaymentForReservation(long reservationId) throws PaymentException {
        try {
            return paymentDAO.findLatestByReservationId(reservationId);
        } catch (Exception e) {
            throw new PaymentException("Failed to retrieve payment: " + e.getMessage());
        }
    }
}