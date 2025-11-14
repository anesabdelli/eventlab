package com.eventlab;

import com.eventlab.config.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Establish db connection at startup
        try {
            Connection dbConnection = DBConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            return;
        }

        // Load JavaFX view
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("views/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello EventLab!");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        // Close DB connection when closing the app
        DBConnection.closeConnection();
        super.stop();
    }

    public static void main(String[] args) {
        launch();

    }
}