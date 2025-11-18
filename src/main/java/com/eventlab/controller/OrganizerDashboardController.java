package com.eventlab.controller;

import com.eventlab.model.user.Organizer;
import com.eventlab.service.AuthService;
import com.eventlab.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for organizer dashboard
 * Shows event list by default
 */
public class OrganizerDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button createEventButton;
    @FXML private Button myEventsButton;
    @FXML private Button statisticsButton;
    @FXML private Button logoutButton;
    @FXML private BorderPane contentArea;

    private final SessionManager sessionManager;
    private final AuthService authService;

    public OrganizerDashboardController() {
        this.sessionManager = SessionManager.getInstance();
        this.authService = new AuthService();
    }

    @FXML
    public void initialize() {
        System.out.println("🎯 OrganizerDashboardController initialized");

        // Display welcome message
        Organizer organizer = sessionManager.getCurrentOrganizer();
        if (organizer != null) {
            welcomeLabel.setText("Welcome, " + organizer.getUsername() + "!");
            System.out.println("✅ Organizer loaded: " + organizer.getUsername());
        } else {
            welcomeLabel.setText("Welcome, Organizer!");
            System.out.println("⚠️ No organizer in session");
        }

        // ✅ Load MANAGE EVENTS page by default (not create event)
        loadManageEventsPage();
    }

    @FXML
    private void handleCreateEvent() {
        System.out.println("📝 Create Event clicked");
        loadCreateEventPage();
    }

    @FXML
    private void handleMyEvents() {
        System.out.println("📅 My Events clicked");
        loadManageEventsPage();
    }

    @FXML
    private void handleStatistics() {
        System.out.println("📊 Statistics clicked");
        showInfoMessage("Statistics page - Coming soon!");
    }

    @FXML
    private void handleLogout() {
        System.out.println("🚪 Logout clicked");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will be redirected to the login page.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                authService.logout();
                System.out.println("✅ User logged out");

                try {
                    Stage stage = (Stage) logoutButton.getScene().getWindow();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth.fxml"));
                    Scene scene = new Scene(loader.load());
                    scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                    stage.setScene(scene);
                    stage.setTitle("EventLab - Login");
                    System.out.println("✅ Redirected to login");
                } catch (IOException e) {
                    e.printStackTrace();
                    showError("Failed to load login page: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Loads the create event page
     */
    private void loadCreateEventPage() {
        try {
            System.out.println("📂 Loading create-event.fxml...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/create-event.fxml"));
            contentArea.setCenter(loader.load());
            System.out.println("✅ Create event page loaded");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("❌ Failed to load create event page: " + e.getMessage());
            showError("Failed to load create event page: " + e.getMessage());
        }
    }

    /**
     * Loads the manage events page (list of organizer's events)
     */
    private void loadManageEventsPage() {
        try {
            System.out.println("📂 Loading manage-events.fxml...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/manage-events.fxml"));
            contentArea.setCenter(loader.load());
            System.out.println("✅ Manage events page loaded");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("❌ Failed to load manage events page: " + e.getMessage());
            showError("Failed to load manage events page: " + e.getMessage());
        }
    }

    private void showInfoMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}