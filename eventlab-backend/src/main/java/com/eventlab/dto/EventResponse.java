package com.eventlab.dto;
import java.util.Date;
import java.time.LocalTime;

public class EventResponse {
    private String message;
    private String eventTitle;
    private String eventDescription;
    private String eventAddress;
    private Date   eventDate;


    public EventResponse(String message, String eventTitle, String eventDescription, String eventAddress, Date eventDate){
        this.message = message;
        this.eventTitle = eventTitle;
        this.eventDescription = eventDescription;
        this.eventAddress = eventAddress;
        this.eventDate = eventDate;

    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public String getEventAddress() {
        return eventAddress;
    }

    public void setEventAddress(String eventAddress) {
        this.eventAddress = eventAddress;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public void setEventDate(Date eventDate) {
        this.eventDate = eventDate;
    }
}