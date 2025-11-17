package com.eventlab.model.user;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base class for all users in the system
 * Represents common attributes and behavior for Client and Organizer
 */
public abstract class User {
    protected Long userId;
    protected String username;
    protected String email;
    protected String password;
    protected String accountType; // "client" or "organizer"
    protected LocalDateTime createdAt;

    /**
     * Default constructor
     */
    public User() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructor with all fields except ID (for new users)
     */
    public User(String username, String email, String password, String accountType) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.accountType = accountType;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Full constructor with ID (for existing users from database)
     */
    public User(Long userId, String username, String email, String password,
                String accountType, LocalDateTime createdAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.password = password;
        this.accountType = accountType;
        this.createdAt = createdAt;
    }

    /**
     * Abstract method to get user role
     */
    public abstract String getRole();

    /**
     * Abstract method to display user-specific dashboard
     */
    public abstract void displayDashboard();

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", accountType='" + accountType + '\'' +
                '}';
    }
}
