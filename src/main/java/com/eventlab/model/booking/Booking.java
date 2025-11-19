package com.eventlab.model.booking;

import com.eventlab.model.user.User;

import java.time.LocalDateTime;

public class Booking {
    private Long bookingId;
    private LocalDateTime bookingDate;
    private Float totalAmount;
    private Status status = Status.PENDING;
    private LocalDateTime cancelledDate;
    private Integer participants;
    private Integer quantity;
    private Integer unitPrice;
    private Long eventId;
    private Long categoryId;
    private Long userId;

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
            this.totalAmount = (float) this.quantity * this.unitPrice;
        }

        public void confirmStatus() {
            this.status = Status.CONFIRMED;
        }

        public void cancelStatus() {
            this.status = Status.CANCELLED;
            this.cancelledDate = LocalDateTime.now();
        }

    //    Setters & Getters
    public Long getBookingId() {return bookingId;}
    public void setBookingId(Long bookingId) {this.bookingId = bookingId;}

    public LocalDateTime getBookingDate() {return bookingDate;}
    public void setBookingDate(LocalDateTime bookingDate) {this.bookingDate = bookingDate;}

    public Float getTotalAmount() {return totalAmount;}
    public void setTotalAmount(Float totalAmount) {this.totalAmount = totalAmount;}

    public Status getStatus() {return status;}
    public void setStatus(Status status) {this.status = status;}

    public LocalDateTime getCancelledDate() {return cancelledDate;}
    public void setCancelledDate(LocalDateTime cancelledDate) {this.cancelledDate = cancelledDate;}

    public Integer getParticipants() {return participants;}
    public void setParticipants(Integer participants) {this.participants = participants;}

    public Integer getQuantity() {return quantity;}
    public void setQuantity(Integer quantity) {this.quantity = quantity;}

    public Integer getUnitPrice() {return unitPrice;}
    public void setUnitPrice(Integer unitPrice) {this.unitPrice = unitPrice;}

    public Long getEventId() {return eventId;}
    public void setEventId(Long eventId) {this.eventId = eventId;}

    public Long getCategoryId() {return categoryId;}
    public void setCategoryId(Long categoryId) {this.categoryId = categoryId;}

    public Long getUserId() {return userId;}
    public void setUserId(Long userId) {this.userId = userId;}
}
