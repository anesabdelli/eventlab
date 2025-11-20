package com.eventlab.model.event;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents an event in the system
 * Implements IEvent interface
 */
public class Event implements IEvent {

    private Long eventId;
    private String title;
    private String artist;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private String address;
    private String city;
    private Double latitude;
    private Double longitude;
    private String description;
    private String type;
    private Long userId;  // organizer_id

    // Constructors
    public Event() {}

    public Event(String title, String artist, LocalDate eventDate, LocalTime eventTime,
                 String address, String city, Double latitude, Double longitude,
                 String description, String type, Long userId) {
        this.title = title;
        this.artist = artist;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.address = address;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.type = type;
        this.userId = userId;
    }

    // Getters and Setters
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public LocalTime getEventTime() { return eventTime; }
    public void setEventTime(LocalTime eventTime) { this.eventTime = eventTime; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    @Override
    public String toString() {
        return "Event{" +
                "eventId=" + eventId +
                ", title='" + title + '\'' +
                ", city='" + city + '\'' +
                ", date=" + eventDate +
                '}';
    }
}
