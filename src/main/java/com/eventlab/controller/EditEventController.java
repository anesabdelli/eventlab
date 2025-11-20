package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.IEvent;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for editing an existing event
 * Extends BaseEventFormController for shared category management logic
 */
public class EditEventController extends BaseEventFormController {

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
    private IEvent currentEvent;
    private Runnable onSaveCallback;

    public EditEventController() {
        this.eventService = new EventService();
    }

    @FXML
    public void initialize() {
        if (typeComboBox != null) {
            typeComboBox.getItems().addAll(EVENT_TYPES);
        }

        if (statusLabel != null) {
            statusLabel.setText("");
        }
    }

    public void setEvent(IEvent event) {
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
        timeField.setText(currentEvent.getEventTime().format(DateTimeFormatter.ofPattern(TIME_FORMAT)));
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
                addCategoryRow(categoriesContainer);
            } else {
                for (TicketCategory cat : categories) {
                    addCategoryRow(categoriesContainer, cat);
                }
            }

        } catch (ValidationException e) {
            showError("Failed to load categories: " + e.getMessage());
            addCategoryRow(categoriesContainer);
        }
    }

    @FXML
    private void addCategoryRow() {
        addCategoryRow(categoriesContainer);
    }

    @FXML
    private void handleSave() {
        clearStatus();

        try {
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            String address = addressField.getText().trim();
            String city = cityField.getText().trim();
            String type = typeComboBox.getValue();
            String description = descriptionArea.getText().trim();

            // Validate required fields
            validateRequiredFields(title, artist, eventDatePicker.getValue(), address, city);

            // Parse time
            LocalTime eventTime = parseTime(timeField.getText());

            // Update event object
            currentEvent.setTitle(title);
            currentEvent.setArtist(artist);
            currentEvent.setEventDate(eventDatePicker.getValue());
            currentEvent.setEventTime(eventTime);
            currentEvent.setAddress(address);
            currentEvent.setCity(city);
            currentEvent.setType(type);
            currentEvent.setDescription(description);

            // Validate and parse categories
            List<TicketCategory> categories = validateAndParseCategories();

            eventService.updateEventWithCategories(currentEvent, categories);

            showSuccess("Event updated successfully!");

            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (ValidationException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        cancelButton.getScene().getWindow().hide();
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().clear();
        statusLabel.getStyleClass().add("status-error");
    }

    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().clear();
        statusLabel.getStyleClass().add("status-success");
    }

    private void clearStatus() {
        statusLabel.setText("");
    }
}