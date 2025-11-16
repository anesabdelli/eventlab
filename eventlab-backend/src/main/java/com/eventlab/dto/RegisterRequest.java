package com.eventlab.dto;

import com.eventlab.model.User;

public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private User.AccountType accountType;

    // Constructors
    public RegisterRequest() {}

    public RegisterRequest(String username, String email, String password, User.AccountType accountType) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.accountType = accountType;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public User.AccountType getAccountType() { return accountType; }
    public void setAccountType(User.AccountType accountType) { this.accountType = accountType; }
}
