package com.eventlab.model.event;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Interface defining the contract for Event entities
 */
public interface IEvent {
    
    // ID
    Long getEventId();
    void setEventId(Long eventId);
    
    // Basic Info
    String getTitle();
    void setTitle(String title);
    
    String getArtist();
    void setArtist(String artist);
    
    String getDescription();
    void setDescription(String description);
    
    String getType();
    void setType(String type);
    
    // Date & Time
    LocalDate getEventDate();
    void setEventDate(LocalDate eventDate);
    
    LocalTime getEventTime();
    void setEventTime(LocalTime eventTime);
    
    // Location
    String getAddress();
    void setAddress(String address);
    
    String getCity();
    void setCity(String city);
    
    Double getLatitude();
    void setLatitude(Double latitude);
    
    Double getLongitude();
    void setLongitude(Double longitude);
    
    // Organizer
    Long getUserId();
    void setUserId(Long userId);
}
