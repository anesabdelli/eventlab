package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.IEvent;
import com.eventlab.service.EventService;
import com.eventlab.util.EventFilterService;
import com.eventlab.util.EventFilterService.FilterCriteria;
import com.eventlab.util.ui.EventCardBuilder;
import com.eventlab.util.ui.EventDetailsDialogBuilder;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * Controller for browsing events (Client view)
 * Displays events as full-width cards with modern design
 * Refactored to follow SRP - delegates UI building and filtering to separate classes
 */
public class BrowseEventsController {

    @FXML private VBox eventsContainer;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> cityFilterCombo;
    @FXML private ComboBox<String> typeFilterCombo;
    @FXML private TextField minPriceField;
    @FXML private TextField maxPriceField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label statusLabel;

    private final EventService eventService;
    private final EventFilterService filterService;
    private final EventCardBuilder cardBuilder;
    private final EventDetailsDialogBuilder detailsBuilder;
    private final ObservableList<IEvent> eventsList;

    public BrowseEventsController() {
        this.eventService = new EventService();
        this.filterService = new EventFilterService(eventService);
        this.cardBuilder = new EventCardBuilder(eventService);
        this.detailsBuilder = new EventDetailsDialogBuilder(eventService);
        this.eventsList = FXCollections.observableArrayList();
        
        // Configure callbacks
        this.cardBuilder.setOnBookAction(this::openBookingDialog);
        this.cardBuilder.setOnDetailsAction(this::showEventDetails);
        this.detailsBuilder.setOnBookAction(this::openBookingDialog);
    }

    @FXML
    public void initialize() {
        loadAllEvents();
        loadFilters();
    }

    private void loadAllEvents() {
        try {
            List<IEvent> events = eventService.getAllEvents();
            eventsList.setAll(events);
            displayEventsAsCards(events);
            updateStatus(events.size() + " event(s) available");
        } catch (ValidationException e) {
            showError("Failed to load events: " + e.getMessage());
        }
    }

    private void loadFilters() {
        try {
            // Load cities
            List<String> cities = filterService.getAllCities();
            cityFilterCombo.getItems().clear();
            cityFilterCombo.getItems().add("All Cities");
            cityFilterCombo.getItems().addAll(cities);
            cityFilterCombo.setValue("All Cities");

            // Load types
            typeFilterCombo.getItems().clear();
            typeFilterCombo.getItems().addAll(filterService.getAllTypes());
            typeFilterCombo.setValue("All Types");

        } catch (ValidationException e) {
            showError("Failed to load filters: " + e.getMessage());
        }
    }

    /**
     * Displays events as full-width cards
     */
    private void displayEventsAsCards(List<IEvent> events) {
        eventsContainer.getChildren().clear();

        if (events.isEmpty()) {
            eventsContainer.getChildren().add(cardBuilder.buildEmptyState());
            return;
        }

        for (IEvent event : events) {
            eventsContainer.getChildren().add(cardBuilder.buildEventCard(event));
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText();

        try {
            List<IEvent> events = filterService.searchEvents(keyword);
            displayEventsAsCards(events);
            updateStatus(keyword.trim().isEmpty() 
                ? events.size() + " event(s) available"
                : events.size() + " event(s) found for \"" + keyword.trim() + "\"");
        } catch (ValidationException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleFilter() {
        try {
            FilterCriteria criteria = buildFilterCriteria();
            
            if (!validatePriceInputs()) {
                return;
            }

            List<IEvent> events = filterService.applyFilters(criteria);
            displayEventsAsCards(events);
            updateStatus(events.size() + " event(s) match filters");

        } catch (ValidationException e) {
            showError("Filter failed: " + e.getMessage());
        }
    }

    /**
     * Builds filter criteria from UI inputs
     */
    private FilterCriteria buildFilterCriteria() {
        FilterCriteria criteria = new FilterCriteria();
        criteria.setCity(cityFilterCombo.getValue());
        criteria.setType(typeFilterCombo.getValue());
        criteria.setMinPrice(FilterCriteria.parsePrice(minPriceField.getText()));
        criteria.setMaxPrice(FilterCriteria.parsePrice(maxPriceField.getText()));
        criteria.setStartDate(startDatePicker.getValue());
        criteria.setEndDate(endDatePicker.getValue());
        return criteria;
    }

    /**
     * Validates price input fields
     */
    private boolean validatePriceInputs() {
        String minPriceStr = minPriceField.getText().trim();
        String maxPriceStr = maxPriceField.getText().trim();
        
        if (!minPriceStr.isEmpty() && FilterCriteria.parsePrice(minPriceStr) == null) {
            showError("Invalid minimum price format");
            return false;
        }
        if (!maxPriceStr.isEmpty() && FilterCriteria.parsePrice(maxPriceStr) == null) {
            showError("Invalid maximum price format");
            return false;
        }
        return true;
    }

    @FXML
    private void handleClearFilters() {
        searchField.clear();
        cityFilterCombo.setValue("All Cities");
        typeFilterCombo.setValue("All Types");
        minPriceField.clear();
        maxPriceField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        loadAllEvents();
    }

    /**
     * Opens the booking dialog for the selected event
     */
    private void openBookingDialog(IEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Booking.fxml"));
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Book Event - " + event.getTitle());
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);

            BookingController controller = loader.getController();
            controller.setEvent(event);

            stage.showAndWait();

            // Refresh events after booking to update available seats
            loadAllEvents();

        } catch (IOException e) {
            showError("Failed to open booking window: " + e.getMessage());
        }
    }

    /**
     * Shows event details dialog
     */
    private void showEventDetails(IEvent event) {
        try {
            detailsBuilder.showEventDetails(event);
        } catch (ValidationException e) {
            showError("Failed to load event details: " + e.getMessage());
        }
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #555;");
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }
}