// src/main/java/com/eventlab/model/payment/Payment.java
package com.eventlab.model.payment;

import com.eventlab.util.payment.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a payment in the system.
 */
public class Payment {
    private Long id;
    private long reservationId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private PaymentStatus paymentStatus = PaymentStatus.pending;

    public Payment() {}

    public Payment(long reservationId, BigDecimal amount) {
        this.reservationId = reservationId;
        this.amount = amount;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getReservationId() { return reservationId; }
    public void setReservationId(long reservationId) { this.reservationId = reservationId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
}