package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import com.eventlab.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Controller for creating events with dynamic ticket categories
 * Extends BaseEventFormController for shared category management logic
 */
public class CreateEventController extends BaseEventFormController {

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

    private final EventService eventService;
    private final SessionManager sessionManager;

    public CreateEventController() {
        this.eventService = new EventService();
        this.sessionManager = SessionManager.getInstance();
    }

    @FXML
    public void initialize() {
        if (typeComboBox != null) {
            typeComboBox.getItems().addAll(EVENT_TYPES);
            typeComboBox.setValue(DEFAULT_EVENT_TYPE);
        }

        if (statusLabel != null) {
            statusLabel.setText("");
        }

        addCategoryRow();
    }

    /**
     * Adds a new category row
     */
    @FXML
    private void addCategoryRow() {
        addCategoryRow(categoriesContainer);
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

            // Validate required fields
            validateRequiredFields(title, artist, eventDate, address, city);

            // Validate date not in past
            if (eventDate.isBefore(LocalDate.now())) {
                showError("Event date cannot be in the past");
                return;
            }

            // Parse time
            LocalTime eventTime = parseTime(timeStr);

            // Validate and parse categories
            List<TicketCategory> categories = validateAndParseCategories();

            // Get organizer ID
            Long organizerId = sessionManager.getCurrentUserId();
            if (organizerId == null) {
                showError("You must be logged in to create events");
                return;
            }

            // Create event with categories
            eventService.createEventWithCategories(
                    title, artist, eventDate, eventTime, address, city,
                    description, type, organizerId, categories
            );

            showSuccess("Event created successfully with " + categories.size() + " categories!");
            clearForm();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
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
        typeComboBox.setValue(DEFAULT_EVENT_TYPE);
        descriptionArea.clear();

        // Clear categories and add one default
        categoriesContainer.getChildren().clear();
        categoryRows.clear();
        addCategoryRow();
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error");
        statusLabel.getStyleClass().add("status-label-error");
    }

    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error");
        statusLabel.getStyleClass().add("status-label-success");
    }

    private void clearStatus() {
        statusLabel.setText("");
    }
}
