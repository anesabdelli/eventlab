package com.eventlab.model;

public class User {
    private Long userId;
    private String username;
    private String email;
    private String accountType;

    public User(Long userId, String username, String email, String accountType) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.accountType = accountType;
    }

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public boolean isOrganizer() {
        return "organisateur".equals(accountType);
    }

    public boolean isClient() {
        return "client".equals(accountType);
    }
}