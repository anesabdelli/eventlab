package com.eventlab.controller;

import com.eventlab.model.user.User;
import com.eventlab.service.AuthService;
import com.eventlab.exception.AuthenticationException;
import com.eventlab.exception.ValidationException;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;

import java.io.IOException;

/**
 * Controller for authentication (login and registration) screen
 * Handles user interactions for login and registration
 */
public class AuthController {

    // Login fields
    @FXML private TextField loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private Button loginButton;
    @FXML private Label loginErrorLabel;

    // Registration fields
    @FXML private TextField registerUsername;
    @FXML private TextField registerEmail;
    @FXML private PasswordField registerPassword;
    @FXML private PasswordField registerConfirmPassword;
    @FXML private ComboBox<String> registerAccountType;
    @FXML private Button registerButton;
    @FXML private Label registerErrorLabel;

    // Tabs
    @FXML private TabPane tabPane;
    @FXML private Tab loginTab;
    @FXML private Tab registerTab;

    private final AuthService authService;

    /**
     * Constructor
     */
    public AuthController() {
        this.authService = new AuthService();
    }

    /**
     * Initializes the controller
     * Called automatically after FXML loading
     */
    @FXML
    public void initialize() {
        // Setup account type ComboBox
        if (registerAccountType != null) {
            registerAccountType.getItems().addAll("Client", "Organizer");
            registerAccountType.setValue("Client");
        }

        // Clear error labels
        if (loginErrorLabel != null) loginErrorLabel.setText("");
        if (registerErrorLabel != null) registerErrorLabel.setText("");
    }

    /**
     * Handles login button click
     */
    @FXML
    private void handleLogin() {
        // Clear previous error
        loginErrorLabel.setText("");

        // Get input values
        String email = loginEmail.getText().trim();
        String password = loginPassword.getText();

        // Validate inputs are not empty
        if (email.isEmpty() || password.isEmpty()) {
            showError(loginErrorLabel, "Please fill in all fields");
            return;
        }

        try {
            // Attempt login
            User user = authService.login(email, password);

            showSuccess("Login successful! Welcome " + user.getUsername());
            // Login successful - navigate to appropriate dashboard
            navigateToDashboard(user);

        } catch (ValidationException e) {
            showError(loginErrorLabel, e.getMessage());
        } catch (AuthenticationException e) {
            showError(loginErrorLabel, "Invalid email or password");
        }
    }

    /**
     * Handles registration button click
     */
    @FXML
    private void handleRegister() {
        // Clear previous error
        registerErrorLabel.setText("");

        // Get input values
        String username = registerUsername.getText().trim();
        String email = registerEmail.getText().trim();
        String password = registerPassword.getText();
        String confirmPassword = registerConfirmPassword.getText();
        String accountType = registerAccountType.getValue().toLowerCase();

        // Validate inputs are not empty
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError(registerErrorLabel, "Please fill in all fields");
            return;
        }

        // Validate passwords match
        if (!password.equals(confirmPassword)) {
            showError(registerErrorLabel, "Passwords do not match");
            return;
        }

        try {
            // Attempt registration
            User user = authService.register(username, email, password, accountType);

            // Registration successful - show success message
            showSuccess("Registration successful! You can now login.");

            // Switch to login tab
            if (tabPane != null && loginTab != null) {
                tabPane.getSelectionModel().select(loginTab);
            }

            // Clear registration form
            clearRegistrationForm();

        } catch (ValidationException e) {
            showError(registerErrorLabel, e.getMessage());
        } catch (AuthenticationException e) {
            showError(registerErrorLabel, e.getMessage());
        }
    }

    /**
     * Navigates to the appropriate dashboard based on user role
     *
     * @param user the logged in user
     */
    private void navigateToDashboard(User user) {
        try {
            Stage stage = (Stage) loginButton.getScene().getWindow();
            FXMLLoader loader;

            if (user.getRole().equals("CLIENT")) {
                loader = new FXMLLoader(getClass().getResource("/fxml/client-dashboard.fxml"));
            } else {
                //waiting organizer dashboard
                loader = new FXMLLoader(getClass().getResource("/fxml/organizer-dashboard.fxml"));
            }

            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("EventLab - " + user.getRole() + " Dashboard");

        } catch (IOException e) {
            e.printStackTrace();
            showError(loginErrorLabel, "Failed to load dashboard");
        }
    }

    /**
     * Shows an error message in the specified label
     *
     * @param label the label to display error in
     * @param message the error message
     */
    private void showError(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: red;");
    }

    /**
     * Shows a success message dialog
     *
     * @param message the success message
     */
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Clears all registration form fields
     */
    private void clearRegistrationForm() {
        registerUsername.clear();
        registerEmail.clear();
        registerPassword.clear();
        registerConfirmPassword.clear();
        registerAccountType.setValue("Client");
        registerErrorLabel.setText("");
    }
}