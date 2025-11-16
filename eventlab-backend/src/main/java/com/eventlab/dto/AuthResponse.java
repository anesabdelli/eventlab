package com.eventlab.dto;

public class AuthResponse {
    private String message;
    private Long userId;
    private String accountType;

    public AuthResponse(String message, Long userId, String accountType) {
        this.message = message;
        this.userId = userId;
        this.accountType = accountType;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
}
