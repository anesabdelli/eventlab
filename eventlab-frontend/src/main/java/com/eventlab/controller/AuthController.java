package com.eventlab.controller;

import com.eventlab.service.AuthService;
import com.eventlab.utils.SessionManager;
import com.eventlab.model.User;
import com.google.gson.JsonObject;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class AuthController {

    @FXML private Button loginTab, registerTab;
    @FXML private VBox loginForm, registerForm;

    // Login fields
    @FXML private TextField loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private Label loginError;

    // Register fields
    @FXML private TextField registerUsername, registerEmail;
    @FXML private PasswordField registerPassword;
    @FXML private ComboBox<String> accountType;
    @FXML private Label registerError;

    private AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        // Initialiser les valeurs du ComboBox
        accountType.setItems(FXCollections.observableArrayList("client", "organisateur"));
        accountType.getSelectionModel().selectFirst();
    }

    @FXML
    public void switchToLogin() {
        loginForm.setVisible(true);
        loginForm.setManaged(true);
        registerForm.setVisible(false);
        registerForm.setManaged(false);

        loginTab.getStyleClass().add("tab-active");
        registerTab.getStyleClass().remove("tab-active");

        loginError.setVisible(false);
    }

    @FXML
    public void switchToRegister() {
        registerForm.setVisible(true);
        registerForm.setManaged(true);
        loginForm.setVisible(false);
        loginForm.setManaged(false);

        registerTab.getStyleClass().add("tab-active");
        loginTab.getStyleClass().remove("tab-active");

        registerError.setVisible(false);
    }

    @FXML
    public void handleLogin() {
        String email = loginEmail.getText().trim();
        String password = loginPassword.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showLoginError("Veuillez remplir tous les champs");
            return;
        }

        try {
            JsonObject response = authService.login(email, password);

            long userId = response.get("userId").getAsLong();
            String accountTypeValue = response.get("accountType").getAsString();

            User user = new User(userId, "", email, accountTypeValue);
            SessionManager.getInstance().setCurrentUser(user);

            System.out.println("Login successful: " + response);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("Connexion réussie ! Bienvenue " + email);
            alert.showAndWait();

        } catch (Exception e) {
            showLoginError(e.getMessage());
        }
    }

    @FXML
    public void handleRegister() {
        String username = registerUsername.getText().trim();
        String email = registerEmail.getText().trim();
        String password = registerPassword.getText();
        String type = accountType.getValue();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || type == null) {
            showRegisterError("Veuillez remplir tous les champs");
            return;
        }

        if (password.length() < 6) {
            showRegisterError("Le mot de passe doit contenir au moins 6 caractères");
            return;
        }

        try {
            JsonObject response = authService.register(username, email, password, type);
            System.out.println("Registration successful: " + response);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("Inscription réussie ! Vous pouvez maintenant vous connecter.");
            alert.showAndWait();

            registerUsername.clear();
            registerEmail.clear();
            registerPassword.clear();
            accountType.getSelectionModel().selectFirst();
            switchToLogin();

        } catch (Exception e) {
            showRegisterError(e.getMessage());
        }
    }

    private void showLoginError(String message) {
        loginError.setText(message);
        loginError.setVisible(true);
    }

    private void showRegisterError(String message) {
        registerError.setText(message);
        registerError.setVisible(true);
    }
}