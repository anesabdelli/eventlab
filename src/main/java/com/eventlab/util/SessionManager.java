package com.eventlab.util;

import com.eventlab.model.user.User;
import com.eventlab.model.user.Client;
import com.eventlab.model.user.Organizer;

/**
 * Manages user session throughout the application
 * Singleton pattern to maintain single session instance
 */
public class SessionManager {

    private static SessionManager instance;
    private User currentUser;

    /**
     * Private constructor for singleton pattern
     */
    private SessionManager() {}

    /**
     * Gets the singleton instance of SessionManager
     *
     * @return the SessionManager instance
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Logs in a user and stores them in the session
     *
     * @param user the user to log in
     */
    public void login(User user) {
        this.currentUser = user;
        System.out.println("User logged in: " + user.getUsername() + " (" + user.getRole() + ")");
    }

    /**
     * Logs out the current user
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("User logged out: " + currentUser.getUsername());
        }
        this.currentUser = null;
    }

    /**
     * Checks if a user is currently logged in
     *
     * @return true if user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Gets the currently logged in user
     *
     * @return the current user, or null if no user is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Gets the user ID of the currently logged in user
     *
     * @return the user ID, or null if no user is logged in
     */
    public Long getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : null;
    }

    /**
     * Checks if the current user is a client
     *
     * @return true if current user is a client, false otherwise
     */
    public boolean isClient() {
        return currentUser instanceof Client;
    }

    /**
     * Checks if the current user is an organizer
     *
     * @return true if current user is an organizer, false otherwise
     */
    public boolean isOrganizer() {
        return currentUser instanceof Organizer;
    }

    /**
     * Gets the current user as a Client
     *
     * @return the current user cast as Client, or null if not a client
     */
    public Client getCurrentClient() {
        return isClient() ? (Client) currentUser : null;
    }

    /**
     * Gets the current user as an Organizer
     *
     * @return the current user cast as Organizer, or null if not an organizer
     */
    public Organizer getCurrentOrganizer() {
        return isOrganizer() ? (Organizer) currentUser : null;
    }

    /**
     * Updates the current user's information in the session
     *
     * @param user the updated user object
     */
    public void updateCurrentUser(User user) {
        if (currentUser != null && currentUser.getUserId().equals(user.getUserId())) {
            this.currentUser = user;
            System.out.println("🔄 User session updated");
        }
    }
}