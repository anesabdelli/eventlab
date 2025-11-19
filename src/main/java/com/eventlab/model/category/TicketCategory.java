package com.eventlab.model.category;

/**
 * Represents a ticket category for an event
 * Maps to CATEGORY_SEAT table
 */
public class TicketCategory {

    private Long categoryId;
    private Long eventId;
    private String title;           // e.g., "Standard", "VIP"
    private Double price;
    private Integer totalSeats;
    private Integer availableSeats;

    // Constructors
    public TicketCategory() {}

    public TicketCategory(Long eventId, String title, Double price,
                          Integer totalSeats, Integer availableSeats) {
        this.eventId = eventId;
        this.title = title;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    // Getters and Setters
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }

    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }

    @Override
    public String toString() {
        return "TicketCategory{" +
                "title='" + title + '\'' +
                ", price=" + price +
                ", availableSeats=" + availableSeats + "/" + totalSeats +
                '}';
    }
}