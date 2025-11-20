package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.event.Event;
import com.eventlab.model.event.IEvent;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Event operations
 */
public class EventDAO {

    /**
     * Creates a new event in the database
     */
    public IEvent createEvent(IEvent event) throws SQLException {
        String sql = "INSERT INTO EVENT (title, artist, event_date, time, address, city, " +
                "latitude, longitude, description, type, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getArtist());
            stmt.setDate(3, Date.valueOf(event.getEventDate()));
            stmt.setTime(4, Time.valueOf(event.getEventTime()));
            stmt.setString(5, event.getAddress());
            stmt.setString(6, event.getCity());
            stmt.setDouble(7, event.getLatitude() != null ? event.getLatitude() : 0.0);
            stmt.setDouble(8, event.getLongitude() != null ? event.getLongitude() : 0.0);
            stmt.setString(9, event.getDescription());
            stmt.setString(10, event.getType());
            stmt.setLong(11, event.getUserId());

            int affected = stmt.executeUpdate();

            if (affected == 0) {
                throw new SQLException("Creating event failed, no rows affected");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    event.setEventId(generatedKeys.getLong(1));
                    return event;
                } else {
                    throw new SQLException("Creating event failed, no ID obtained");
                }
            }
        }
    }

    /**
     * Gets all events
     */
    public List<IEvent> getAllEvents() throws SQLException {
        String sql = "SELECT * FROM EVENT ORDER BY event_date DESC";
        List<IEvent> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                events.add(extractEventFromResultSet(rs));
            }
        }

        return events;
    }

    /**
     * Gets events by organizer ID (user_id)
     */
    public List<IEvent> getEventsByOrganizer(Long organizerId) throws SQLException {
        String sql = "SELECT * FROM EVENT WHERE user_id = ? ORDER BY event_date DESC";
        List<IEvent> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, organizerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(extractEventFromResultSet(rs));
                }
            }
        }

        return events;
    }

    /**
     * Gets event by ID
     */
    public IEvent getEventById(Long eventId) throws SQLException {
        String sql = "SELECT * FROM EVENT WHERE event_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractEventFromResultSet(rs);
                }
            }
        }

        return null;
    }

    /**
     * Updates an existing event
     */
    public void updateEvent(IEvent event) throws SQLException {
        String sql = "UPDATE EVENT SET title = ?, artist = ?, event_date = ?, time = ?, " +
                "address = ?, city = ?, latitude = ?, longitude = ?, description = ?, type = ? " +
                "WHERE event_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getArtist());
            stmt.setDate(3, Date.valueOf(event.getEventDate()));
            stmt.setTime(4, Time.valueOf(event.getEventTime()));
            stmt.setString(5, event.getAddress());
            stmt.setString(6, event.getCity());
            stmt.setDouble(7, event.getLatitude() != null ? event.getLatitude() : 0.0);
            stmt.setDouble(8, event.getLongitude() != null ? event.getLongitude() : 0.0);
            stmt.setString(9, event.getDescription());
            stmt.setString(10, event.getType());
            stmt.setLong(11, event.getEventId());

            stmt.executeUpdate();
        }
    }

    /**
     * Deletes an event
     */
    public void deleteEvent(Long eventId) throws SQLException {
        String sql = "DELETE FROM EVENT WHERE event_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);
            stmt.executeUpdate();
        }
    }

    /**
     * Searches events by keyword
     */
    public List<IEvent> searchEvents(String keyword) throws SQLException {
        String sql = "SELECT * FROM EVENT WHERE " +
                "LOWER(title) LIKE ? OR " +
                "LOWER(artist) LIKE ? OR " +
                "LOWER(city) LIKE ? " +
                "ORDER BY event_date DESC";

        List<IEvent> events = new ArrayList<>();
        String searchPattern = "%" + keyword.toLowerCase() + "%";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(extractEventFromResultSet(rs));
                }
            }
        }

        return events;
    }

    /**
     * Filters events by city
     */
    public List<IEvent> filterByCity(String city) throws SQLException {
        String sql = "SELECT * FROM EVENT WHERE LOWER(city) = ? ORDER BY event_date DESC";
        List<IEvent> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, city.toLowerCase());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(extractEventFromResultSet(rs));
                }
            }
        }

        return events;
    }

    /**
     * Filters events by date range
     */
    public List<IEvent> filterByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM EVENT WHERE event_date BETWEEN ? AND ? ORDER BY event_date ASC";
        List<IEvent> events = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(extractEventFromResultSet(rs));
                }
            }
        }

        return events;
    }

    /**
     * Gets all unique cities
     */
    public List<String> getAllCities() throws SQLException {
        String sql = "SELECT DISTINCT city FROM EVENT ORDER BY city";
        List<String> cities = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                cities.add(rs.getString("city"));
            }
        }

        return cities;
    }

    /**
     * Extracts Event object from ResultSet
     */
    private IEvent extractEventFromResultSet(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setEventId(rs.getLong("event_id"));
        event.setTitle(rs.getString("title"));
        event.setArtist(rs.getString("artist"));
        event.setEventDate(rs.getDate("event_date").toLocalDate());
        event.setEventTime(rs.getTime("time").toLocalTime());
        event.setAddress(rs.getString("address"));
        event.setCity(rs.getString("city"));
        event.setLatitude(rs.getDouble("latitude"));
        event.setLongitude(rs.getDouble("longitude"));
        event.setDescription(rs.getString("description"));
        event.setType(rs.getString("type"));
        event.setUserId(rs.getLong("user_id"));
        return event;
    }
}