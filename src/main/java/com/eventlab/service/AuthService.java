package com.eventlab.service;

import com.eventlab.dao.UserDAO;
import com.eventlab.model.user.User;
import com.eventlab.exception.AuthenticationException;
import com.eventlab.exception.ValidationException;
import com.eventlab.util.PasswordUtil;
import com.eventlab.util.ValidationUtil;
import com.eventlab.util.SessionManager;

import java.sql.SQLException;

/**
 * Service layer for authentication operations
 * Handles business logic for registration, login, and logout
 */
public class AuthService {

    private final UserDAO userDAO;
    private final SessionManager sessionManager;

    /**
     * Constructor
     */
    public AuthService() {
        this.userDAO = new UserDAO();
        this.sessionManager = SessionManager.getInstance();
    }

    /**
     * Registers a new user
     *
     * @param username the username
     * @param email the email address
     * @param plainPassword the plain text password
     * @param accountType the account type ("client" or "organizer")
     * @return the created User object
     * @throws ValidationException if input validation fails
     * @throws AuthenticationException if registration fails
     */
    public User register(String username, String email, String plainPassword, String accountType)
            throws ValidationException, AuthenticationException {

        // Validate username
        if (!ValidationUtil.isValidUsername(username)) {
            throw new ValidationException("Username must be 3-20 alphanumeric characters");
        }

        // Validate email
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }

        // Validate password
        if (!PasswordUtil.isValidPassword(plainPassword)) {
            throw new ValidationException(PasswordUtil.getPasswordRequirements());
        }

        // Validate account type
        if (!accountType.equalsIgnoreCase("client") && !accountType.equalsIgnoreCase("organizer")) {
            throw new ValidationException("Account type must be 'client' or 'organizer'");
        }

        try {
            // Hash the password
            String hashedPassword = PasswordUtil.hashPassword(plainPassword);

            // Register user in database
            User user = userDAO.register(username, email, hashedPassword, accountType.toLowerCase());

            System.out.println("✅ User registered successfully: " + username);
            return user;

        } catch (SQLException e) {
            throw new AuthenticationException("Registration failed: " + e.getMessage(), e);
        }
    }

    /**
     * Authenticates a user and creates a session
     *
     * @param email the email address
     * @param plainPassword the plain text password
     * @return the authenticated User object
     * @throws ValidationException if input validation fails
     * @throws AuthenticationException if authentication fails
     */
    public User login(String email, String plainPassword)
            throws ValidationException, AuthenticationException {

        // Validate email
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }

        // Validate password is not empty
        if (!ValidationUtil.isNotEmpty(plainPassword)) {
            throw new ValidationException("Password cannot be empty");
        }

        try {
            // Get user from database
            User user = userDAO.login(email, plainPassword);

            // Verify password
            if (!PasswordUtil.checkPassword(plainPassword, user.getPassword())) {
                throw new AuthenticationException("Invalid email or password");
            }

            // Create session
            sessionManager.login(user);

            System.out.println("✅ User logged in successfully: " + user.getUsername());
            return user;

        } catch (SQLException e) {
            throw new AuthenticationException("Login failed: " + e.getMessage(), e);
        }
    }

    /**
     * Logs out the current user
     */
    public void logout() {
        sessionManager.logout();
        System.out.println("✅ User logged out successfully");
    }

    /**
     * Checks if a user is currently logged in
     *
     * @return true if user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    /**
     * Gets the currently logged in user
     *
     * @return the current User, or null if not logged in
     */
    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }
}