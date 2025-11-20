package com.eventlab.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Utility class for navigation between views
 * Preserves window position and size when switching scenes
 */
public class NavigationHelper {

    private static final String STYLESHEET_PATH = "/css/style.css";

    private NavigationHelper() {
        // Utility class
    }

    /**
     * Navigates to a new view while preserving window state
     * @param stage The current stage
     * @param fxmlPath Path to the FXML file (e.g., "/fxml/login.fxml")
     * @param title New window title
     * @throws IOException if FXML file cannot be loaded
     */
    public static void navigateTo(Stage stage, String fxmlPath, String title) throws IOException {
        // Save current window state
        double x = stage.getX();
        double y = stage.getY();
        double width = stage.getWidth();
        double height = stage.getHeight();
        boolean maximized = stage.isMaximized();
        boolean wasResizable = stage.isResizable();

        // Load new scene
        FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(fxmlPath));
        Parent root = loader.load();
        
        Scene currentScene = stage.getScene();
        
        // Reuse existing scene if possible, otherwise create new one
        if (currentScene != null) {
            currentScene.setRoot(root);
        } else {
            Scene newScene = new Scene(root);
            newScene.getStylesheets().add(NavigationHelper.class.getResource(STYLESHEET_PATH).toExternalForm());
            stage.setScene(newScene);
        }

        // Set window title
        stage.setTitle(title);

        // Enable resizing for dashboards, keep login non-resizable
        if (title.contains("Dashboard")) {
            stage.setResizable(true);
            stage.setMinWidth(1100);
            stage.setMinHeight(700);
            
            // Expand window if coming from login
            if (!wasResizable || width < 1100) {
                stage.setWidth(1200);
                stage.setHeight(750);
                stage.centerOnScreen();
            } else {
                // Restore previous state
                if (!maximized) {
                    stage.setX(x);
                    stage.setY(y);
                    stage.setWidth(width);
                    stage.setHeight(height);
                }
            }
        } else {
            // Login page - not resizable
            stage.setResizable(false);
            if (!maximized) {
                stage.setX(x);
                stage.setY(y);
                stage.setWidth(width);
                stage.setHeight(height);
            }
        }
        
        stage.setMaximized(maximized);
    }

    /**
     * Navigates to a view with default title
     * @param stage The current stage
     * @param fxmlPath Path to the FXML file
     * @throws IOException if FXML file cannot be loaded
     */
    public static void navigateTo(Stage stage, String fxmlPath) throws IOException {
        navigateTo(stage, fxmlPath, "EventLab");
    }

    /**
     * Loads content into a parent container (for dashboard content areas)
     * @param fxmlPath Path to the FXML file
     * @return The loaded Parent node
     * @throws IOException if FXML file cannot be loaded
     */
    public static Parent loadContent(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(fxmlPath));
        return loader.load();
    }
}
