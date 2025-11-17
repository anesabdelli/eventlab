package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.user.User;
import com.eventlab.model.user.Client;
import com.eventlab.model.user.Organizer;
import com.eventlab.exception.AuthenticationException;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data Access Object for User operations
 * Handles all database interactions for users
 */
public class UserDAO {

    /**
     * Registers a new user in the database
     *
     * @param username the username
     * @param email the email address
     * @param hashedPassword the hashed password
     * @param accountType the account type ("client" or "organizer")
     * @return the created User object
     * @throws SQLException if database operation fails
     * @throws AuthenticationException if email already exists
     */
    public User register(String username, String email, String hashedPassword, String accountType)
            throws SQLException, AuthenticationException {

        // Check if email already exists
        if (emailExists(email)) {
            throw new AuthenticationException("Email already registered");
        }

        String sql = "INSERT INTO USER (username, email, password, account_type, created_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            LocalDateTime now = LocalDateTime.now();

            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, hashedPassword);
            stmt.setString(4, accountType);
            stmt.setTimestamp(5, Timestamp.valueOf(now));

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Creating user failed, no rows affected");
            }

            // Get generated ID
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long userId = generatedKeys.getLong(1);

                    // Create and return appropriate User object
                    if ("client".equalsIgnoreCase(accountType)) {
                        return new Client(userId, username, email, hashedPassword, accountType, now);
                    } else {
                        return new Organizer(userId, username, email, hashedPassword, accountType, now);
                    }
                } else {
                    throw new SQLException("Creating user failed, no ID obtained");
                }
            }
        }
    }

    /**
     * Authenticates a user and returns their details
     *
     * @param email the email address
     * @param hashedPassword the hashed password
     * @return the User object if authentication successful
     * @throws SQLException if database operation fails
     * @throws AuthenticationException if credentials are invalid
     */
    public User login(String email, String hashedPassword) throws SQLException, AuthenticationException {

        String sql = "SELECT user_id, username, email, password, account_type, created_at " +
                "FROM USER WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Long userId = rs.getLong("user_id");
                    String username = rs.getString("username");
                    String storedPassword = rs.getString("password");
                    String accountType = rs.getString("account_type");
                    LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();

                    // Password verification should be done in service layer
                    // Here we just return the user with stored password
                    if ("client".equalsIgnoreCase(accountType)) {
                        System.out.println(accountType);
                        return new Client(userId, username, email, storedPassword, accountType, createdAt);
                    } else {
                        return new Organizer(userId, username, email, storedPassword, accountType, createdAt);
                    }
                } else {
                    throw new AuthenticationException("Invalid email or password");
                }
            }
        }
    }

    /**
     * Checks if an email already exists in the database
     *
     * @param email the email to check
     * @return true if email exists, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USER WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Gets a user by their ID
     *
     * @param userId the user ID
     * @return the User object
     * @throws SQLException if database operation fails
     * @throws AuthenticationException if user not found
     */
    public User getUserById(Long userId) throws SQLException, AuthenticationException {

        String sql = "SELECT user_id, username, email, password, account_type, created_at " +
                "FROM USER WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String username = rs.getString("username");
                    String email = rs.getString("email");
                    String password = rs.getString("password");
                    String accountType = rs.getString("account_type");
                    LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();

                    if ("client".equalsIgnoreCase(accountType)) {
                        return new Client(userId, username, email, password, accountType, createdAt);
                    } else {
                        return new Organizer(userId, username, email, password, accountType, createdAt);
                    }
                } else {
                    throw new AuthenticationException("User not found");
                }
            }
        }
    }

    /**
     * Updates user information
     *
     * @param user the user with updated information
     * @throws SQLException if database operation fails
     */
    public void updateUser(User user) throws SQLException {
        String sql = "UPDATE USER SET username = ?, email = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setLong(3, user.getUserId());

            stmt.executeUpdate();
        }
    }

    /**
     * Deletes a user from the database
     *
     * @param userId the ID of the user to delete
     * @throws SQLException if database operation fails
     */
    public void deleteUser(Long userId) throws SQLException {
        String sql = "DELETE FROM USER WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.executeUpdate();
        }
    }
}
