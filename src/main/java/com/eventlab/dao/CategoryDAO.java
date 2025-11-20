package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.category.TicketCategory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for ticket categories
 */
public class CategoryDAO {

    /**
     * Creates a new ticket category
     */
    public TicketCategory createCategory(TicketCategory category) throws SQLException {
        String sql = "INSERT INTO CATEGORY_SEAT (event_id, title, price, total_seats, available_seats) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, category.getEventId());
            stmt.setString(2, category.getTitle());
            stmt.setDouble(3, category.getPrice());
            stmt.setInt(4, category.getTotalSeats());
            stmt.setInt(5, category.getAvailableSeats());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    category.setCategoryId(rs.getLong(1));
                    return category;
                }
            }
        }
        return null;
    }

    /**
     * Gets all categories for an event
     */
    public List<TicketCategory> getCategoriesByEvent(Long eventId) throws SQLException {
        String sql = "SELECT * FROM CATEGORY_SEAT WHERE event_id = ?";
        List<TicketCategory> categories = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    categories.add(extractCategoryFromResultSet(rs));
                }
            }
        }

        return categories;
    }

    /**
     * Deletes all categories for an event
     */
    public void deleteCategoriesByEvent(Long eventId) throws SQLException {
        String sql = "DELETE FROM CATEGORY_SEAT WHERE event_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);
            stmt.executeUpdate();
        }
    }

    /**
     * Updates available seats for a category (reduces by quantity)
     */
    public boolean updateAvailableSeats(Long categoryId, int quantity) throws SQLException {
        String sql = "UPDATE CATEGORY_SEAT SET available_seats = available_seats - ? " +
                "WHERE category_id = ? AND available_seats >= ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setLong(2, categoryId);
            stmt.setInt(3, quantity);

            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    /**
     * Gets a category by ID
     */
    public TicketCategory getCategoryById(Long categoryId) throws SQLException {
        String sql = "SELECT * FROM CATEGORY_SEAT WHERE category_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractCategoryFromResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Restores available seats for a category (increases by quantity)
     * Used when cancelling a booking
     * Ensures available_seats doesn't exceed total_seats
     */
    public boolean restoreAvailableSeats(Long categoryId, int quantity) throws SQLException {
        String sql = "UPDATE CATEGORY_SEAT " +
                "SET available_seats = LEAST(available_seats + ?, total_seats) " +
                "WHERE category_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setLong(2, categoryId);

            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    private TicketCategory extractCategoryFromResultSet(ResultSet rs) throws SQLException {
        TicketCategory category = new TicketCategory();
        category.setCategoryId(rs.getLong("category_id"));
        category.setEventId(rs.getLong("event_id"));
        category.setTitle(rs.getString("title"));
        category.setPrice(rs.getDouble("price"));
        category.setTotalSeats(rs.getInt("total_seats"));
        category.setAvailableSeats(rs.getInt("available_seats"));
        return category;
    }
}