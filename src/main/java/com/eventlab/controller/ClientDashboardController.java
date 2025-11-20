package com.eventlab.controller;

import com.eventlab.model.user.Client;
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
 * Controller for client dashboard
 * Handles navigation and client-specific features
 */
public class ClientDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button logoutButton;
    @FXML private BorderPane contentArea;

    private final SessionManager sessionManager;
    private final AuthService authService;

    public ClientDashboardController() {
        this.sessionManager = SessionManager.getInstance();
        this.authService = new AuthService();
    }

    @FXML
    public void initialize() {
        // Display welcome message with client name
        Client client = sessionManager.getCurrentClient();
        if (client != null) {
            welcomeLabel.setText("Welcome, " + client.getUsername() + "!");
        }

        // Load browse events page by default
        loadBrowseEventsPage();
    }

    @FXML
    private void handleBrowseEvents() {
        loadBrowseEventsPage();
    }

    @FXML
    private void handleMyReservations() {
        loadMyReservationsPage();
    }

    @FXML
    private void handleLogout() {
        // Confirm logout
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will be redirected to the login page.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Logout
                authService.logout();

                // Redirect to login page
                try {
                    Stage stage = (Stage) logoutButton.getScene().getWindow();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth.fxml"));
                    Scene scene = new Scene(loader.load());
                    scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                    stage.setScene(scene);
                    stage.setTitle("EventLab - Login");
                } catch (IOException e) {
                    System.err.println("Failed to load login page: " + e.getMessage());
                    showError("Failed to load login page");
                }
            }
        });
    }

    private void loadBrowseEventsPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/browse-events.fxml"));
            contentArea.setCenter(loader.load());
        } catch (IOException e) {
            System.err.println("Failed to load browse events page: " + e.getMessage());
            showError("Failed to load browse events page");
        }
    }

    private void loadMyReservationsPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/my-reservations.fxml"));
            contentArea.setCenter(loader.load());
        } catch (IOException e) {
            System.err.println("Failed to load my reservations page: " + e.getMessage());
            showError("Failed to load my reservations page");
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
