package com.eventlab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main application class
 * Entry point for the EventLab JavaFX application
 */
public class App extends Application {

    /**
     * Starts the JavaFX application
     *
     * @param primaryStage the primary stage
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the authentication FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth.fxml"));
            Scene scene = new Scene(loader.load());

            // Load CSS stylesheet
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            // Configure stage
            primaryStage.setTitle("EventLab - Login");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(700);
            primaryStage.setMinHeight(650);
            primaryStage.setWidth(700);
            primaryStage.setHeight(650);
            primaryStage.setResizable(false);

            // Center on screen
            primaryStage.centerOnScreen();

            // Show the stage
            primaryStage.show();

            System.out.println("EventLab Application Started");

        } catch (IOException e) {
            System.err.println("Failed to load application: " + e.getMessage());
        }
    }

    /**
     * Main method - application entry point
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}