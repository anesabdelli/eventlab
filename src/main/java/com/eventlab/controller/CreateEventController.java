package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import com.eventlab.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for creating events with dynamic ticket categories
 */
public class CreateEventController {

    @FXML private TextField titleField;
    @FXML private TextField artistField;
    @FXML private DatePicker eventDatePicker;
    @FXML private TextField timeField;
    @FXML private TextField addressField;
    @FXML private TextField cityField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextArea descriptionArea;
    @FXML private VBox categoriesContainer;
    @FXML private Label statusLabel;
    @FXML private Button createButton;
    @FXML private Button clearButton;

    private final EventService eventService;
    private final SessionManager sessionManager;
    private final List<CategoryFormRow> categoryRows = new ArrayList<>();

    public CreateEventController() {
        this.eventService = new EventService();
        this.sessionManager = SessionManager.getInstance();
    }

    @FXML
    public void initialize() {
        System.out.println("🎯 CreateEventController initialized");

        // Setup event types
        if (typeComboBox != null) {
            typeComboBox.getItems().addAll(
                    "Concert", "Conference", "Sport", "Theater",
                    "Festival", "Exhibition", "Workshop", "Other"
            );
            typeComboBox.setValue("Concert");
        }

        // Clear status
        if (statusLabel != null) {
            statusLabel.setText("");
        }

        // Add initial category
        addCategoryRow();
    }

    /**
     * Adds a new category row
     */
    @FXML
    private void addCategoryRow() {
        VBox categoryBox = new VBox(10);
        categoryBox.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-border-color: #e0e0e0; -fx-border-radius: 8;");

        // Header with delete button
        HBox header = new HBox(10);
        header.setStyle("-fx-alignment: center-left;");
        Label categoryLabel = new Label("Category " + (categoryRows.size() + 1));
        categoryLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button deleteButton = new Button("🗑️ Delete");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
        deleteButton.setOnAction(e -> {
            categoriesContainer.getChildren().remove(categoryBox);
            categoryRows.removeIf(row -> row.container == categoryBox);
            updateCategoryLabels();
        });

        // Don't show delete button if it's the only category
        if (categoryRows.size() > 0) {
            header.getChildren().addAll(categoryLabel, deleteButton);
        } else {
            header.getChildren().add(categoryLabel);
        }

        categoryBox.getChildren().add(header);

        // Form fields
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);

        // Category Name
        Label nameLabel = new Label("Category Name *");
        nameLabel.setStyle("-fx-font-weight: bold;");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., Standard, VIP");
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 0, 1);

        // Price
        Label priceLabel = new Label("Price (€) *");
        priceLabel.setStyle("-fx-font-weight: bold;");
        TextField priceField = new TextField();
        priceField.setPromptText("e.g., 50.00");
        grid.add(priceLabel, 1, 0);
        grid.add(priceField, 1, 1);

        // Total Seats
        Label seatsLabel = new Label("Total Seats *");
        seatsLabel.setStyle("-fx-font-weight: bold;");
        TextField seatsField = new TextField();
        seatsField.setPromptText("e.g., 100");
        grid.add(seatsLabel, 0, 2);
        grid.add(seatsField, 0, 3);

        categoryBox.getChildren().add(grid);

        // Store reference
        CategoryFormRow row = new CategoryFormRow(categoryBox, nameField, priceField, seatsField);
        categoryRows.add(row);

        // Add to container
        if (categoriesContainer != null) {
            categoriesContainer.getChildren().add(categoryBox);
        }

        System.out.println("✅ Category row added (total: " + categoryRows.size() + ")");
    }

    /**
     * Updates category labels after deletion
     */
    private void updateCategoryLabels() {
        for (int i = 0; i < categoryRows.size(); i++) {
            VBox container = categoryRows.get(i).container;
            HBox header = (HBox) container.getChildren().get(0);
            Label label = (Label) header.getChildren().get(0);
            label.setText("Category " + (i + 1));
        }
    }

    @FXML
    private void handleCreateEvent() {
        clearStatus();

        try {
            // Get event data
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            LocalDate eventDate = eventDatePicker.getValue();
            String timeStr = timeField.getText().trim();
            String address = addressField.getText().trim();
            String city = cityField.getText().trim();
            String type = typeComboBox.getValue();
            String description = descriptionArea.getText().trim();

            // Parse time
            LocalTime eventTime;
            try {
                eventTime = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"));
            } catch (DateTimeParseException e) {
                showError("Invalid time format. Use HH:MM (e.g., 20:00)");
                return;
            }

            // Get categories
            List<TicketCategory> categories = new ArrayList<>();
            for (CategoryFormRow row : categoryRows) {
                String catName = row.nameField.getText().trim();
                String priceStr = row.priceField.getText().trim();
                String seatsStr = row.seatsField.getText().trim();

                if (catName.isEmpty() || priceStr.isEmpty() || seatsStr.isEmpty()) {
                    showError("All category fields are required");
                    return;
                }

                try {
                    Double price = Double.parseDouble(priceStr);
                    Integer seats = Integer.parseInt(seatsStr);

                    TicketCategory category = new TicketCategory(null, catName, price, seats, seats);
                    categories.add(category);

                } catch (NumberFormatException e) {
                    showError("Invalid price or seats format in category: " + catName);
                    return;
                }
            }

            // Get organizer ID
            Long organizerId = sessionManager.getCurrentUserId();
            if (organizerId == null) {
                showError("You must be logged in to create events");
                return;
            }

            // Create event with categories
            Event event = eventService.createEventWithCategories(
                    title, artist, eventDate, eventTime, address, city,
                    description, type, organizerId, categories
            );

            showSuccess("Event created successfully with " + categories.size() + " categories!");
            clearForm();

        } catch (ValidationException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
        clearStatus();
    }

    private void clearForm() {
        titleField.clear();
        artistField.clear();
        eventDatePicker.setValue(null);
        timeField.clear();
        addressField.clear();
        cityField.clear();
        typeComboBox.setValue("Concert");
        descriptionArea.clear();

        // Clear categories and add one default
        categoriesContainer.getChildren().clear();
        categoryRows.clear();
        addCategoryRow();
    }

    private void showError(String message) {
        statusLabel.setText("❌ " + message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }

    private void showSuccess(String message) {
        statusLabel.setText("✅ " + message);
        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }

    private void clearStatus() {
        statusLabel.setText("");
    }

    /**
     * Inner class to hold category form fields
     */
    private static class CategoryFormRow {
        VBox container;
        TextField nameField;
        TextField priceField;
        TextField seatsField;

        CategoryFormRow(VBox container, TextField nameField, TextField priceField, TextField seatsField) {
            this.container = container;
            this.nameField = nameField;
            this.priceField = priceField;
            this.seatsField = seatsField;
        }
    }
}