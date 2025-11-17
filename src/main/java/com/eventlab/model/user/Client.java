package com.eventlab.model.user;

import java.time.LocalDateTime;

/**
 * Represents a client user who can browse and book events
 */
public class Client extends User {

    /**
     * Default constructor
     */
    public Client() {
        super();
        this.accountType = "client";
    }

    /**
     * Constructor for new client registration
     */
    public Client(String username, String email, String password) {
        super(username, email, password, "client");
    }

    /**
     * Full constructor for loading client from database
     */
    public Client(Long userId, String username, String email, String password,
                  String accountType, LocalDateTime createdAt) {
        super(userId, username, email, password, accountType, createdAt);
    }

    @Override
    public String getRole() {
        return "CLIENT";
    }

    @Override
    public void displayDashboard() {
        System.out.println("=== Client Dashboard ===");
        System.out.println("Welcome, " + username);
        System.out.println("Browse and book events");
    }

    @Override
    public String toString() {
        return "Client{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}