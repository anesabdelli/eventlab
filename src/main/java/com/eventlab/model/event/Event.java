package com.eventlab.model.event;

import java.util.Date;

public class Event implements EventTab{

    private int event_id;
    private String title;
    private String artist;
    private Date eventDate;
    private String time;
    private String address;
    private String city;
    private double latitude;
    private double longitude;
    private String description;
    private String type;
    private int userId;

    // Constructeur avec ID
    public Event(int event_id, String title, String artist, Date eventDate, String time,
                 String address, String city, double latitude, double longitude,
                 String description, String type, int userId) {

        this.event_id = event_id;
        this.title = title;
        this.artist = artist;
        this.eventDate = eventDate;
        this.time = time;
        this.address = address;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.type = type;
        this.userId = userId;
    }

    // Constructeur sans ID
    public Event(String title, String artist, Date eventDate, String time,
                 String address, String city, double latitude, double longitude,
                 String description, String type, int userId) {

        this.title = title;
        this.artist = artist;
        this.eventDate = eventDate;
        this.time = time;
        this.address = address;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.type = type;
        this.userId = userId;
    }

    public Event() {}

    // Getters/setters en camelCase


    public int getEvent_id() {
        return event_id;
    }

    public void setEvent_id(int event_id) {
        this.event_id = event_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public void setEventDate(Date eventDate) {
        this.eventDate = eventDate;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public String getEventDetails() {
        return "";
    }

    @Override
    public Boolean isAvaible() {
        return null;
    }

    @Override
    public Double CalculateRevenue() {
        return 0.0;
    }
}
