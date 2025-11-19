package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for editing an existing event
 */
public class EditEventController {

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
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private final EventService eventService;
    private Event currentEvent;
    private final List<CategoryFormRow> categoryRows = new ArrayList<>();
    private Runnable onSaveCallback;

    public EditEventController() {
        this.eventService = new EventService();
    }

    @FXML
    public void initialize() {
        System.out.println("🎯 EditEventController initialized");

        if (typeComboBox != null) {
            typeComboBox.getItems().addAll(
                    "Concert", "Conference", "Sport", "Theater",
                    "Festival", "Exhibition", "Workshop", "Other"
            );
        }

        if (statusLabel != null) {
            statusLabel.setText("");
        }
    }

    public void setEvent(Event event) {
        this.currentEvent = event;
        populateFields();
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    private void populateFields() {
        if (currentEvent == null) return;

        titleField.setText(currentEvent.getTitle());
        artistField.setText(currentEvent.getArtist());
        eventDatePicker.setValue(currentEvent.getEventDate());
        timeField.setText(currentEvent.getEventTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        addressField.setText(currentEvent.getAddress());
        cityField.setText(currentEvent.getCity());
        typeComboBox.setValue(currentEvent.getType());
        descriptionArea.setText(currentEvent.getDescription());

        loadCategories();
    }

    private void loadCategories() {
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(currentEvent.getEventId());

            categoriesContainer.getChildren().clear();
            categoryRows.clear();

            if (categories.isEmpty()) {
                addCategoryRow();
            } else {
                for (TicketCategory cat : categories) {
                    addCategoryRow(cat);
                }
            }

        } catch (ValidationException e) {
            showError("Failed to load categories: " + e.getMessage());
            addCategoryRow();
        }
    }

    @FXML
    private void addCategoryRow() {
        addCategoryRow(null);
    }

    private void addCategoryRow(TicketCategory existingCategory) {
        VBox categoryBox = new VBox(10);
        categoryBox.getStyleClass().add("category-form-row");

        // Header
        HBox header = new HBox(10);
        Label categoryLabel = new Label("Category " + (categoryRows.size() + 1));
        categoryLabel.getStyleClass().addAll("title-small", "text-bold");

        Button deleteButton = new Button("🗑️ Delete");
        deleteButton.getStyleClass().addAll("btn", "btn-danger");
        deleteButton.setOnAction(e -> {
            categoriesContainer.getChildren().remove(categoryBox);
            categoryRows.removeIf(row -> row.container == categoryBox);
            updateCategoryLabels();
        });

        if (categoryRows.size() > 0 || existingCategory == null) {
            header.getChildren().addAll(categoryLabel, deleteButton);
        } else {
            header.getChildren().add(categoryLabel);
        }

        categoryBox.getChildren().add(header);

        // Form fields
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);

        Label nameLabel = new Label("Category Name *");
        nameLabel.getStyleClass().add("text-bold");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., Standard, VIP");
        if (existingCategory != null) {
            nameField.setText(existingCategory.getTitle());
        }
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 0, 1);

        Label priceLabel = new Label("Price (€) *");
        priceLabel.getStyleClass().add("text-bold");
        TextField priceField = new TextField();
        priceField.setPromptText("e.g., 50.00");
        if (existingCategory != null) {
            priceField.setText(String.valueOf(existingCategory.getPrice()));
        }
        grid.add(priceLabel, 1, 0);
        grid.add(priceField, 1, 1);

        Label seatsLabel = new Label("Total Seats *");
        seatsLabel.getStyleClass().add("text-bold");
        TextField seatsField = new TextField();
        seatsField.setPromptText("e.g., 100");
        if (existingCategory != null) {
            seatsField.setText(String.valueOf(existingCategory.getTotalSeats()));
        }
        grid.add(seatsLabel, 0, 2);
        grid.add(seatsField, 0, 3);

        categoryBox.getChildren().add(grid);

        CategoryFormRow row = new CategoryFormRow(categoryBox, nameField, priceField, seatsField);
        categoryRows.add(row);

        categoriesContainer.getChildren().add(categoryBox);
    }

    private void updateCategoryLabels() {
        for (int i = 0; i < categoryRows.size(); i++) {
            VBox container = categoryRows.get(i).container;
            HBox header = (HBox) container.getChildren().get(0);
            Label label = (Label) header.getChildren().get(0);
            label.setText("Category " + (i + 1));
        }
    }

    @FXML
    private void handleSave() {
        clearStatus();

        try {
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            LocalDate eventDate = eventDatePicker.getValue();
            String timeStr = timeField.getText().trim();
            String address = addressField.getText().trim();
            String city = cityField.getText().trim();
            String type = typeComboBox.getValue();
            String description = descriptionArea.getText().trim();

            LocalTime eventTime;
            try {
                eventTime = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"));
            } catch (DateTimeParseException e) {
                showError("Invalid time format. Use HH:MM (e.g., 20:00)");
                return;
            }

            currentEvent.setTitle(title);
            currentEvent.setArtist(artist);
            currentEvent.setEventDate(eventDate);
            currentEvent.setEventTime(eventTime);
            currentEvent.setAddress(address);
            currentEvent.setCity(city);
            currentEvent.setType(type);
            currentEvent.setDescription(description);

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

            eventService.updateEventWithCategories(currentEvent, categories);

            showSuccess("Event updated successfully!");

            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }

        } catch (ValidationException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        cancelButton.getScene().getWindow().hide();
    }

    private void showError(String message) {
        statusLabel.setText("❌ " + message);
        statusLabel.getStyleClass().clear();
        statusLabel.getStyleClass().add("status-error");
    }

    private void showSuccess(String message) {
        statusLabel.setText("✅ " + message);
        statusLabel.getStyleClass().clear();
        statusLabel.getStyleClass().add("status-success");
    }

    private void clearStatus() {
        statusLabel.setText("");
    }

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