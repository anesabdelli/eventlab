package com.eventlab.controller;

import com.eventlab.exception.ValidationException;
import com.eventlab.model.event.Event;
import com.eventlab.model.category.TicketCategory;
import com.eventlab.service.EventService;
import com.eventlab.util.SessionManager;
import com.eventlab.util.EventStatsCalculator;
import com.eventlab.util.ui.ManageEventCardBuilder;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller for managing organizer's events
 * Displays events as interactive cards with management options
 */
public class ManageEventsController {

    @FXML private FlowPane eventsContainer;
    @FXML private Label statusLabel;
    @FXML private TextField searchField;

    private final EventService eventService;
    private final SessionManager sessionManager;
    private final ManageEventCardBuilder cardBuilder;
    private ObservableList<Event> eventsList;

    public ManageEventsController() {
        this.eventService = new EventService();
        this.sessionManager = SessionManager.getInstance();
        this.cardBuilder = new ManageEventCardBuilder(eventService);
        this.eventsList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        // Configure card builder callbacks
        cardBuilder.setOnViewCategories(this::showCategoriesDialog);
        cardBuilder.setOnEdit(this::handleEditEvent);
        cardBuilder.setOnDelete(this::handleDelete);

        loadEvents();

        // Search listener
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
    }

    private void loadEvents() {
        try {
            Long organizerId = sessionManager.getCurrentUserId();
            if (organizerId == null) {
                showError("You must be logged in");
                return;
            }

            List<Event> events = eventService.getEventsByOrganizer(organizerId);
            eventsList.setAll(events);
            displayEventsAsCards(events);

            statusLabel.setText(events.size() + " event(s) found");
            statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error");
            statusLabel.getStyleClass().add("info-label");

            System.out.println("Loaded " + events.size() + " events");

        } catch (ValidationException e) {
            showError("Failed to load events: " + e.getMessage());
        }
    }

    /**
     * Displays events as interactive cards in the FlowPane
     */
    private void displayEventsAsCards(List<Event> events) {
        eventsContainer.getChildren().clear();

        if (events.isEmpty()) {
            eventsContainer.getChildren().add(cardBuilder.buildEmptyState());
            return;
        }

        for (Event event : events) {
            VBox card = cardBuilder.buildEventCard(event);
            eventsContainer.getChildren().add(card);
        }
    }



    private void handleEditEvent(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/edit-event.fxml")
            );
            Parent root = loader.load();
            EditEventController controller = loader.getController();
            controller.setEvent(event);
            controller.setOnSaveCallback(this::handleRefresh);

            Stage stage = new Stage();
            stage.setTitle("Edit Event - " + event.getTitle());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showError("Failed to open edit window: " + e.getMessage());
        }
    }

    private void showCategoriesDialog(Event event) {
        try {
            List<TicketCategory> categories = eventService.getCategoriesByEvent(event.getEventId());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Ticket Categories");
            alert.setHeaderText(event.getTitle() + " - Categories");

            if (categories.isEmpty()) {
                alert.setContentText("No categories found for this event.");
            } else {
                StringBuilder content = new StringBuilder();

                for (TicketCategory cat : categories) {
                    int sold = cat.getTotalSeats() - cat.getAvailableSeats();
                    double revenue = EventStatsCalculator.calculateCategoryRevenue(cat);

                    content.append("📌 ").append(cat.getTitle()).append("\n");
                    content.append("   Price: ").append(String.format("%.2f €", cat.getPrice())).append("\n");
                    content.append("   Seats: ").append(cat.getAvailableSeats())
                            .append(" / ").append(cat.getTotalSeats()).append("\n");
                    content.append("   Sold: ").append(sold).append("\n");
                    content.append("   Revenue: ").append(String.format("%.2f €", revenue)).append("\n\n");
                }

                EventStatsCalculator.EventStats stats = new EventStatsCalculator.EventStats(categories);
                content.append("═══════════════════\n");
                content.append("📊 Total Seats: ").append(stats.getAvailableSeats())
                        .append(" / ").append(stats.getTotalSeats()).append("\n");
                content.append("💰 Total Revenue: ").append(String.format("%.2f €", stats.getTotalRevenue()));

                alert.setContentText(content.toString());
            }

            alert.showAndWait();

        } catch (ValidationException e) {
            showError("Failed to load categories: " + e.getMessage());
        }
    }

    private void handleDelete(Event event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Event");
        alert.setHeaderText("Delete \"" + event.getTitle() + "\"?");
        alert.setContentText("This will also delete all ticket categories and reservations. This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                eventService.deleteEvent(event.getEventId());
                showSuccess("Event deleted successfully");
                loadEvents();
            } catch (ValidationException e) {
                showError("Failed to delete event: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadEvents();
        if (searchField != null) {
            searchField.clear();
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadEvents();
            return;
        }

        try {
            Long organizerId = sessionManager.getCurrentUserId();
            List<Event> allEvents = eventService.getEventsByOrganizer(organizerId);

            List<Event> filtered = allEvents.stream()
                    .filter(event ->
                            event.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                                    event.getArtist().toLowerCase().contains(keyword.toLowerCase()) ||
                                    event.getCity().toLowerCase().contains(keyword.toLowerCase())
                    )
                    .toList();

            displayEventsAsCards(filtered);
            statusLabel.setText(filtered.size() + " event(s) found");

        } catch (ValidationException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error", "info-label");
        statusLabel.getStyleClass().add("status-label-error");
    }

    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-label-success", "status-label-error", "info-label");
        statusLabel.getStyleClass().add("status-label-success");
    }
}