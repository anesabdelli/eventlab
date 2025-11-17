package com.eventlab.model.user;

import java.time.LocalDateTime;

/**
 * Represents an organizer user who can create and manage events
 */
public class Organizer extends User {

    /**
     * Default constructor
     */
    public Organizer() {
        super();
        this.accountType = "organizer";
    }

    /**
     * Constructor for new organizer registration
     */
    public Organizer(String username, String email, String password) {
        super(username, email, password, "organizer");
    }

    /**
     * Full constructor for loading organizer from database
     */
    public Organizer(Long userId, String username, String email, String password,
                     String accountType, LocalDateTime createdAt) {
        super(userId, username, email, password, accountType, createdAt);
    }

    @Override
    public String getRole() {
        return "ORGANIZER";
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== Organizer Dashboard ===");
        System.out.println("Welcome, " + username);
        System.out.println("Create and manage your events");
    }

    @Override
    public String toString() {
        return "Organizer{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}