package com.eventlab.dto;

import java.util.Date;
import java.time.LocalTime;

public class EventRequest {
    private String title;
    private String artist;
    private Date event_date;
    private String time;
    private String address;
    private String city;
    private double latitude;
    private double longitude;
    private String description;
    private String type;
    private int user_id;

    public EventRequest() { }

    // Getters et setters pour tous les champs
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public Date getEvent_date() { return event_date; }
    public void setEvent_date(Date event_date) { this.event_date = event_date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getUser_id() { return user_id; }
    public void setUser_id(int user_id) { this.user_id = user_id; }
}
