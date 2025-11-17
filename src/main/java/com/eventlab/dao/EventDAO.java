package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.event.Event;

import java.sql.*;
import java.time.LocalTime;

/**
 * Data Access Object for event operations
 * Handles all database interactions for events
 */

public class EventDAO {

    public static Event createEvent(String title, String artist, java.util.Date eventDate, String timeStr,
                                    String address, String city, double latitude, double longitude,
                                    String description, String type, int user_id) throws SQLException {

        String sql = "INSERT INTO EVENT (title, artist, event_date, time, address, city, latitude, longitude, description, type, user_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // Conversion String → LocalTime → java.sql.Time
        LocalTime localTime = LocalTime.parse(timeStr);
        java.sql.Time sqlTime = java.sql.Time.valueOf(localTime);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Conversion java.util.Date → java.sql.Date
            java.sql.Date sqlDate = new java.sql.Date(eventDate.getTime());

            stmt.setString(1, title);
            stmt.setString(2, artist);
            stmt.setDate(3, sqlDate);
            stmt.setString(4, timeStr);
            stmt.setString(5, address);
            stmt.setString(6, city);
            stmt.setDouble(7, latitude);
            stmt.setDouble(8, longitude);
            stmt.setString(9, description);
            stmt.setString(10, type);
            stmt.setInt(11, user_id);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Event event = new Event();
                    event.setEvent_id(rs.getInt(1));
                    event.setTitle(title);
                    event.setArtist(artist);
                    event.setDescription(description);
                    event.setEventDate(eventDate);
                    event.setTime(timeStr);
                    event.setAddress(address);
                    event.setCity(city);
                    event.setLatitude(latitude);
                    event.setLongitude(longitude);
                    event.setType(type);
                    event.setUserId(user_id);

                    return event;
                }
            }
        }

        return null;
    }
}


