package com.eventlab.model.booking;

import com.eventlab.model.user.User;

import java.time.LocalDateTime;

public class Booking {
    private long bookingId;
    private LocalDateTime bookingDate;
    private float totalAmount;
    private Status status = Status.PENDING;
    private LocalDateTime cancelledDate;
    private int participants;
    private int quantity;
    private int unitPrice;
    private long eventId;
    private long categoryId;
    private long userId;
//    private Category categoryId;
//    private Event event_id;

//    Complete constructor
    public Booking(long bookingId,
                   LocalDateTime bookingDate, float totalAmount, Status status,
                   LocalDateTime cancelledDate, int participants, int quantity,
                   int unitPrice) {
        this.bookingId = bookingId;
        this.bookingDate = bookingDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.cancelledDate = cancelledDate;
        this.participants = participants;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
//    Constructor without bookingId & cancelledDate
    public Booking(LocalDateTime bookingDate, float totalAmount, Status status,
                   int participants, int quantity, int unitPrice) {
        this.bookingDate = bookingDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.participants = participants;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public void calculateTotalAmount() {
        this.totalAmount = this.quantity * this.unitPrice;
    }

    public void confirmStatus() {
        this.status = Status.CONFIRMED;
    }

    public void cancelStatus() {
        this.status = Status.CANCELLED;
        this.cancelledDate = LocalDateTime.now();
    }

//    Setters & Getters


    public long getEventId() {return eventId;}
    public void setEventId(long eventId) {this.eventId = eventId;}

    public long getCategoryId() {return categoryId;}
    public void setCategoryId(long categoryId) {this.categoryId = categoryId;}

    public long getBookingId() {return bookingId;}
    public void setBookingId(long bookingId) {this.bookingId = bookingId;}

    public LocalDateTime getBookingDate() {return bookingDate;}
    public void setBookingDate(LocalDateTime bookingDate) {this.bookingDate = bookingDate;}

    public float getTotalAmount() {return totalAmount;}
    public void setTotalAmount(float totalAmount) {this.totalAmount = totalAmount;}

    public Status getStatus() {return status;}
    public void setStatus(Status status) {this.status = status;}

    public LocalDateTime getCancelledDate() {return cancelledDate;}
    public void setCancelledDate(LocalDateTime cancelledDate) {this.cancelledDate = cancelledDate;}

    public int getParticipants() {return participants;}
    public void setParticipants(int participants) {this.participants = participants;}

    public int getQuantity() {return quantity;}
    public void setQuantity(int quantity) {this.quantity = quantity;}

    public int getUnitPrice() {return unitPrice;}
    public void setUnitPrice(int unitPrice) {this.unitPrice = unitPrice;}

    public long getUserId() {return userId;}
    public void setUserId(long userId) {this.userId = userId;}
}
