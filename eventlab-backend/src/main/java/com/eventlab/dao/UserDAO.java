package com.eventlab.dao;

import com.eventlab.config.DBConnection;
import com.eventlab.model.User;

import java.sql.*;

public class UserDAO {

    public User register(String username, String email, String password, String accountType) throws SQLException {
        if (emailExists(email)) {
            throw new SQLException("Email already exists");
        }

        String sql = "INSERT INTO USER (username, email, password, account_type) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.setString(4, accountType);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getLong(1));
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setAccountType(accountType);
                    return user;
                }
            }
        }
        throw new SQLException("Failed to register user");
    }

    public User login(String email, String password) throws SQLException {
        String sql = "SELECT user_id, username, email, account_type FROM USER WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getLong("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setAccountType(rs.getString("account_type"));
                    return user;
                }
            }
        }
        throw new SQLException("Invalid email or password");
    }

    private boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USER WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
